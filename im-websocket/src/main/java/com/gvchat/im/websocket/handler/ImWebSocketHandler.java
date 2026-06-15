package com.gvchat.im.websocket.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gvchat.im.common.constant.WsEvents;
import com.gvchat.im.common.dto.ReadReceiptDto;
import com.gvchat.im.common.dto.RecallMessageDto;
import com.gvchat.im.common.dto.SendMessageDto;
import com.gvchat.im.common.dto.WsGroupRoomDto;
import com.gvchat.im.common.dto.WsRtcSignalDto;
import com.gvchat.im.common.dto.WsTypingDto;
import com.gvchat.im.common.enums.ChatType;
import com.gvchat.im.common.enums.MsgType;
import com.gvchat.im.common.enums.SensitiveWordLevel;
import com.gvchat.im.domain.entity.Group;
import com.gvchat.im.domain.entity.Message;
import com.gvchat.im.domain.service.AppConfigService;
import com.gvchat.im.domain.service.ContentFilterService;
import com.gvchat.im.domain.service.GroupService;
import com.gvchat.im.domain.service.MessageService;
import com.gvchat.im.domain.service.OnlineService;
import com.gvchat.im.domain.service.PushService;
import com.gvchat.im.domain.service.RtcIceService;
import com.gvchat.im.domain.service.RtcService;
import com.gvchat.im.websocket.service.ImChatPermissionService;
import com.gvchat.im.websocket.service.WsBroadcastService;
import com.gvchat.im.websocket.session.SessionRegistry;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class ImWebSocketHandler extends TextWebSocketHandler {
    private static final Set<String> RTC_RELEASE = Set.of("hangup", "reject", "busy");
    private static final Set<String> RTC_INCOMING_RESOLVED = Set.of("answer", "reject", "busy");

    private final SessionRegistry sessionRegistry;
    private final OnlineService onlineService;
    private final MessageService messageService;
    private final GroupService groupService;
    private final ImChatPermissionService chatPermissionService;
    private final ContentFilterService contentFilterService;
    private final RtcService rtcService;
    private final RtcIceService rtcIceService;
    private final AppConfigService appConfigService;
    private final PushService pushService;
    private final WsBroadcastService wsBroadcastService;
    private final ObjectMapper objectMapper;

    public ImWebSocketHandler(SessionRegistry sessionRegistry, OnlineService onlineService,
                              MessageService messageService, GroupService groupService,
                              ImChatPermissionService chatPermissionService,
                              ContentFilterService contentFilterService, RtcService rtcService,
                              RtcIceService rtcIceService, AppConfigService appConfigService,
                              PushService pushService, WsBroadcastService wsBroadcastService,
                              ObjectMapper objectMapper) {
        this.sessionRegistry = sessionRegistry;
        this.onlineService = onlineService;
        this.messageService = messageService;
        this.groupService = groupService;
        this.chatPermissionService = chatPermissionService;
        this.contentFilterService = contentFilterService;
        this.rtcService = rtcService;
        this.rtcIceService = rtcIceService;
        this.appConfigService = appConfigService;
        this.pushService = pushService;
        this.wsBroadcastService = wsBroadcastService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        String username = (String) session.getAttributes().get("username");
        if (userId == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        sessionRegistry.register(userId, session);
        onlineService.userOnline(userId, session.getId());
        for (Group group : groupService.getUserGroups(userId)) {
            sessionRegistry.joinGroup(group.getId(), session);
        }
        sendOfflineCatchUp(session, userId);
        emitPendingIncomingCall(session, userId);
        Map<String, Object> status = Map.of("userId", userId, "isOnline", true, "timestamp", System.currentTimeMillis());
        wsBroadcastService.broadcastAll(WsEvents.USER_STATUS_CHANGE, status);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = sessionRegistry.getUserId(session);
        sessionRegistry.unregister(session);
        if (userId != null) {
            boolean fullyOffline = onlineService.userOffline(userId, session.getId());
            if (fullyOffline) {
                Map<String, Object> payload = Map.of("userId", userId, "isOnline", false, "timestamp", System.currentTimeMillis());
                wsBroadcastService.broadcastAll(WsEvents.USER_STATUS_CHANGE, payload);
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Long userId = sessionRegistry.getUserId(session);
        if (userId == null) return;
        String username = (String) session.getAttributes().getOrDefault("username", "");
        @SuppressWarnings("unchecked")
        Map<String, Object> frame = objectMapper.readValue(message.getPayload(), Map.class);
        String event = String.valueOf(frame.get("event"));
        @SuppressWarnings("unchecked")
        Map<String, Object> data = frame.get("data") instanceof Map ? (Map<String, Object>) frame.get("data") : Map.of();

        switch (event) {
            case WsEvents.HEARTBEAT -> wsBroadcastService.sendToSession(session, WsEvents.HEARTBEAT,
                    Map.of("timestamp", System.currentTimeMillis()));
            case WsEvents.CHAT_SEND -> handleChatSend(session, userId, username, data);
            case WsEvents.CHAT_READ -> handleReadReceipt(session, userId, data);
            case WsEvents.CHAT_RECALL -> handleRecall(session, userId, data);
            case WsEvents.CHAT_TYPING -> handleTyping(session, userId, username, data);
            case WsEvents.GROUP_JOIN -> handleGroupJoin(session, userId, data);
            case WsEvents.GROUP_LEAVE -> handleGroupLeave(session, data);
            case WsEvents.RTC_SIGNAL -> handleRtcSignal(session, userId, username, data);
            default -> wsBroadcastService.sendToSession(session, WsEvents.ERROR, Map.of("message", "Unknown event"));
        }
    }

    private void handleChatSend(WebSocketSession session, Long userId, String username, Map<String, Object> data) throws Exception {
        SendMessageDto dto = objectMapper.convertValue(data, SendMessageDto.class);
        Map<String, Object> perm = chatPermissionService.assertCanSend(userId, dto.getChatType(), dto.getToId());
        if (!Boolean.TRUE.equals(perm.get("ok"))) {
            Map<String, Object> err = new HashMap<>();
            err.put("message", perm.get("eventMessage"));
            if (dto.getClientMsgId() != null) err.put("clientMsgId", dto.getClientMsgId());
            wsBroadcastService.sendToSession(session, WsEvents.ERROR, err);
            return;
        }
        if (dto.getMsgType() == MsgType.TEXT && dto.getContent() != null) {
            Map<String, Object> filtered = contentFilterService.filter(dto.getContent());
            if (Boolean.TRUE.equals(filtered.get("hit"))
                    && SensitiveWordLevel.HIGH.equals(filtered.get("level"))) {
                Map<String, Object> err = new HashMap<>();
                err.put("code", "CONTENT_BLOCKED");
                err.put("message", "消息包含违规内容，发送失败");
                if (dto.getClientMsgId() != null) err.put("clientMsgId", dto.getClientMsgId());
                wsBroadcastService.sendToSession(session, WsEvents.ERROR, err);
                return;
            }
            dto.setContent(String.valueOf(filtered.get("content")));
        }
        Message saved = messageService.createMessage(userId, dto);
        Map<String, Object> ack = new HashMap<>();
        ack.put("clientMsgId", dto.getClientMsgId());
        ack.put("msgId", saved.getMsgId());
        ack.put("content", dto.getContent());
        ack.put("timestamp", saved.getCreatedAt());
        wsBroadcastService.sendToSession(session, WsEvents.CHAT_ACK, ack);

        Map<String, Object> receive = buildChatReceivePayload(saved, userId, username, dto);
        if (dto.getChatType() == ChatType.PRIVATE) {
            wsBroadcastService.sendToUser(Long.parseLong(dto.getToId()), WsEvents.CHAT_RECEIVE, receive);
            wsBroadcastService.sendToUser(userId, WsEvents.CHAT_RECEIVE, receive);
            pushService.pushToUser(Long.parseLong(dto.getToId()), username, dto.getContent(),
                    Map.of("chatType", "private", "peerId", String.valueOf(userId), "msgId", saved.getMsgId()));
        } else {
            wsBroadcastService.sendToGroup(Long.parseLong(dto.getToId()), WsEvents.CHAT_RECEIVE, receive, session);
            List<Long> memberIds = groupService.getGroupMembers(Long.parseLong(dto.getToId())).stream()
                    .map(m -> m.getUserId()).filter(id -> !id.equals(userId)).toList();
            pushService.pushToUsers(memberIds, "群消息", username + ": " + dto.getContent(),
                    Map.of("chatType", "group", "peerId", dto.getToId(), "msgId", saved.getMsgId()));
        }
    }

    private void handleReadReceipt(WebSocketSession session, Long userId, Map<String, Object> data) throws Exception {
        ReadReceiptDto dto = objectMapper.convertValue(data, ReadReceiptDto.class);
        messageService.markAsRead(userId, dto.getMsgIds());
        for (String msgId : dto.getMsgIds()) {
            Map<String, Object> notify = Map.of("msgId", msgId, "readBy", userId, "readAt", Instant.now().toString());
            wsBroadcastService.sendToRoom("*", WsEvents.CHAT_READ_NOTIFY, notify, session);
        }
    }

    private void handleRecall(WebSocketSession session, Long userId, Map<String, Object> data) throws Exception {
        RecallMessageDto dto = objectMapper.convertValue(data, RecallMessageDto.class);
        Message message = messageService.recallMessage(userId, dto.getMsgId());
        Map<String, Object> payload = Map.of("msgId", dto.getMsgId(), "recalledBy", userId, "timestamp", Instant.now().toString());
        if (message.getChatType() == ChatType.PRIVATE) {
            wsBroadcastService.sendToUser(Long.parseLong(message.getToId()), WsEvents.CHAT_RECALL_NOTIFY, payload);
            wsBroadcastService.sendToUser(userId, WsEvents.CHAT_RECALL_NOTIFY, payload);
        } else {
            wsBroadcastService.sendToGroup(Long.parseLong(message.getToId()), WsEvents.CHAT_RECALL_NOTIFY, payload, null);
        }
    }

    private void handleTyping(WebSocketSession session, Long userId, String username, Map<String, Object> data) throws Exception {
        WsTypingDto dto = objectMapper.convertValue(data, WsTypingDto.class);
        Map<String, Object> payload = Map.of("userId", userId, "username", username);
        if (dto.getChatType() == ChatType.PRIVATE) {
            wsBroadcastService.sendToUser(Long.parseLong(dto.getToId()), WsEvents.CHAT_TYPING, payload);
        } else {
            wsBroadcastService.sendToGroup(Long.parseLong(dto.getToId()), WsEvents.CHAT_TYPING, payload, session);
        }
    }

    private void handleGroupJoin(WebSocketSession session, Long userId, Map<String, Object> data) throws Exception {
        WsGroupRoomDto dto = objectMapper.convertValue(data, WsGroupRoomDto.class);
        if (!groupService.isMember(dto.getGroupId(), userId)) return;
        sessionRegistry.joinGroup(dto.getGroupId(), session);
        wsBroadcastService.sendToSession(session, WsEvents.GROUP_JOIN, Map.of("groupId", dto.getGroupId(), "success", true));
    }

    private void handleGroupLeave(WebSocketSession session, Map<String, Object> data) throws Exception {
        WsGroupRoomDto dto = objectMapper.convertValue(data, WsGroupRoomDto.class);
        sessionRegistry.leaveGroup(dto.getGroupId(), session);
    }

    private void handleRtcSignal(WebSocketSession session, Long userId, String username, Map<String, Object> data) throws Exception {
        WsRtcSignalDto dto = objectMapper.convertValue(data, WsRtcSignalDto.class);
        long targetId = dto.getTargetUserId();
        if (targetId < 1) {
            wsBroadcastService.sendToSession(session, WsEvents.ERROR, Map.of("message", "Invalid target user"));
            return;
        }
        String actionLower = dto.getAction() != null ? dto.getAction().toLowerCase() : "";
        String callId = dto.getCallId() != null ? dto.getCallId() : rtcService.newCallId();

        if (targetId == userId && "call".equals(actionLower)) {
            wsBroadcastService.sendToUser(userId, WsEvents.RTC_SIGNAL, Map.of(
                    "action", "call_failed", "reason", "call_self", "callId", callId, "targetUserId", targetId));
            return;
        }

        if ("call".equals(actionLower) && dto.getCallId() != null) {
            String mediaType = dto.getMediaType() != null ? dto.getMediaType().toLowerCase() : "video";
            String configKey = "audio".equals(mediaType) ? "feature.voiceCallEnabled" : "feature.videoCallEnabled";
            if (!appConfigService.getBool(configKey)) {
                wsBroadcastService.sendToUser(userId, WsEvents.RTC_SIGNAL, Map.of(
                        "action", "call_failed", "reason", "feature_disabled", "callId", callId, "targetUserId", targetId));
                return;
            }
            if (rtcService.getUserCallId(userId) != null) {
                wsBroadcastService.sendToUser(userId, WsEvents.RTC_SIGNAL, Map.of(
                        "action", "call_failed", "reason", "already_in_call", "callId", callId, "targetUserId", targetId));
                return;
            }
            if (rtcService.getUserCallId(targetId) != null) {
                wsBroadcastService.sendToUser(userId, WsEvents.RTC_SIGNAL, Map.of(
                        "action", "busy", "targetUserId", userId, "callId", callId, "fromUserId", targetId));
                return;
            }
            rtcService.setUserInCall(userId, callId);
            rtcService.setUserInCall(targetId, callId);
            Map<String, Object> pending = new HashMap<>();
            pending.put("callId", callId);
            pending.put("fromUserId", userId);
            pending.put("fromUsername", username);
            pending.put("mediaType", dto.getMediaType() != null ? dto.getMediaType() : "video");
            rtcService.setPendingIncoming(targetId, pending);
        }

        Map<String, Object> forward = new HashMap<>();
        forward.put("action", dto.getAction());
        forward.put("targetUserId", dto.getTargetUserId());
        forward.put("mediaType", dto.getMediaType());
        forward.put("sdp", dto.getSdp());
        forward.put("candidate", dto.getCandidate());
        forward.put("callId", dto.getCallId() != null ? dto.getCallId() : callId);
        forward.put("fromUserId", userId);
        forward.put("fromUsername", username);
        try {
            forward.put("rtcIceConfig", Map.of("iceServers", rtcIceService.getIceServers()));
        } catch (Exception ignored) {
        }
        wsBroadcastService.sendToUser(targetId, WsEvents.RTC_SIGNAL, forward);

        if (RTC_INCOMING_RESOLVED.contains(actionLower) && dto.getCallId() != null) {
            wsBroadcastService.sendToUser(userId, WsEvents.RTC_SIGNAL, Map.of(
                    "action", "incoming_resolved", "callId", dto.getCallId(), "reason", actionLower, "fromUserId", userId));
        }
        if (dto.getCallId() != null && RTC_RELEASE.contains(actionLower)) {
            rtcService.clearUserInCall(userId);
            rtcService.clearUserInCall(targetId);
            rtcService.clearPendingIncoming(userId);
            rtcService.clearPendingIncoming(targetId);
        }
    }

    private void sendOfflineCatchUp(WebSocketSession session, Long userId) throws Exception {
        List<Message> offline = messageService.getOfflineMessages(userId);
        if (offline.isEmpty()) return;
        Map<String, Object> batch = Map.of("type", "batch", "messages", offline);
        wsBroadcastService.sendToSession(session, WsEvents.CHAT_RECEIVE, batch);
    }

    private void emitPendingIncomingCall(WebSocketSession session, Long userId) throws Exception {
        Map<String, Object> pending = rtcService.getPendingIncoming(userId);
        if (pending == null) return;
        Map<String, Object> signal = new HashMap<>(pending);
        signal.put("action", "call");
        signal.put("targetUserId", userId);
        try {
            signal.put("rtcIceConfig", Map.of("iceServers", rtcIceService.getIceServers()));
        } catch (Exception ignored) {
        }
        wsBroadcastService.sendToSession(session, WsEvents.RTC_SIGNAL, signal);
    }

    private Map<String, Object> buildChatReceivePayload(Message message, Long senderId, String senderUsername, SendMessageDto dto) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("msgId", message.getMsgId());
        payload.put("from", senderId);
        payload.put("fromUsername", senderUsername);
        payload.put("toId", dto.getToId());
        payload.put("chatType", dto.getChatType().getValue());
        payload.put("msgType", dto.getMsgType().getValue());
        payload.put("content", dto.getContent());
        if (dto.getReplyMsgId() != null) payload.put("replyMsgId", dto.getReplyMsgId());
        if (dto.getAtUsers() != null) payload.put("atUsers", dto.getAtUsers());
        payload.put("timestamp", message.getCreatedAt());
        return payload;
    }
}
