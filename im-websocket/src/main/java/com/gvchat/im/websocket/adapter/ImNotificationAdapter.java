package com.gvchat.im.websocket.adapter;

import com.gvchat.im.common.port.ImNotificationPort;
import com.gvchat.im.websocket.service.WsBroadcastService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ImNotificationAdapter implements ImNotificationPort {
    private final WsBroadcastService wsBroadcastService;

    public ImNotificationAdapter(WsBroadcastService wsBroadcastService) {
        this.wsBroadcastService = wsBroadcastService;
    }

    @Override
    public void sendToUser(long userId, String event, Map<String, Object> data) {
        wsBroadcastService.sendToUser(userId, event, data != null ? data : Map.of());
    }

    @Override
    public void sendToGroup(long groupId, String event, Map<String, Object> data) {
        wsBroadcastService.sendToGroup(groupId, event, data != null ? data : Map.of(), null);
    }

    @Override
    public void broadcast(String event, Map<String, Object> data) {
        wsBroadcastService.broadcastAll(event, data != null ? data : Map.of());
    }

    public void notifyFriendRequest(long toUserId, long fromUserId, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("fromUserId", fromUserId);
        data.put("message", message);
        data.put("timestamp", java.time.Instant.now().toString());
        sendToUser(toUserId, com.gvchat.im.common.constant.WsEvents.FRIEND_REQUEST_NOTIFY, data);
    }

    public void notifyFriendAccept(long toUserId, long fromUserId) {
        Map<String, Object> data = new HashMap<>();
        data.put("fromUserId", fromUserId);
        data.put("timestamp", java.time.Instant.now().toString());
        sendToUser(toUserId, com.gvchat.im.common.constant.WsEvents.FRIEND_ACCEPT_NOTIFY, data);
    }
}
