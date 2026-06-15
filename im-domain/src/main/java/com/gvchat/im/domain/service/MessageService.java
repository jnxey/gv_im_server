package com.gvchat.im.domain.service;

import com.gvchat.im.common.constant.AppConstants;
import com.gvchat.im.common.constant.RedisKeys;
import com.gvchat.im.common.dto.MessageHistoryDto;
import com.gvchat.im.common.dto.SearchMessageDto;
import com.gvchat.im.common.dto.SendMessageDto;
import com.gvchat.im.common.enums.ChatType;
import com.gvchat.im.common.enums.MsgStatus;
import com.gvchat.im.common.enums.MsgType;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.common.util.SnowflakeIdGenerator;
import com.gvchat.im.domain.entity.Message;
import com.gvchat.im.domain.entity.MessageReadStatus;
import com.gvchat.im.domain.repository.MessageReadStatusRepository;
import com.gvchat.im.domain.repository.MessageRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageService {
    private final MessageRepository messageRepository;
    private final MessageReadStatusRepository readStatusRepository;
    private final StringRedisTemplate redisTemplate;
    private final SnowflakeIdGenerator snowflakeIdGenerator;
    private final com.gvchat.im.domain.service.AppConfigService appConfigService;
    @Lazy
    @Autowired
    private com.gvchat.im.domain.service.FriendService friendService;
    @Lazy
    @Autowired
    private com.gvchat.im.domain.service.GroupService groupService;

public Message createMessage(Long fromUserId, SendMessageDto dto) {
        Message existing = tryReturnExistingByClientMsgId(dto);
        if (existing != null) return existing;
        String msgId = snowflakeIdGenerator.nextId();
        Message message = Message.builder()
                .msgId(msgId)
                .fromUserId(fromUserId)
                .toId(dto.getToId())
                .chatType(dto.getChatType())
                .msgType(dto.getMsgType())
                .content(dto.getContent())
                .clientMsgId(dto.getClientMsgId())
                .replyMsgId(dto.getReplyMsgId())
                .atUsers(dto.getAtUsers())
                .status(MsgStatus.SENT)
                .createdAt(LocalDateTime.now())
                .build();
        Message saved = messageRepository.save(message);
        if (dto.getClientMsgId() != null && !dto.getClientMsgId().isBlank()) {
            redisTemplate.opsForValue().set(
                    RedisKeys.MSG_DEDUP + dto.getClientMsgId(), msgId,
                    Duration.ofSeconds(AppConstants.MSG_DEDUP_TTL_SEC));
        }
        return saved;
    }

    public Message recallMessage(Long userId, String msgId) {
        if (!appConfigService.getBool("feature.recallEnabled")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Recall disabled");
        }
        Message message = messageRepository.findByMsgId(msgId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Message not found"));
        if (!message.getFromUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not message owner");
        }
        if (message.getCreatedAt().isBefore(LocalDateTime.now().minusSeconds(AppConstants.RECALL_WINDOW_MS / 1000))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Recall window expired");
        }
        message.setStatus(MsgStatus.RECALLED);
        message.setMsgType(MsgType.RECALL);
        message.setContent("消息已撤回");
        return messageRepository.save(message);
    }

    public Map<String, Object> deleteMessageForEveryone(Long userId, String msgId) {
        Message message = messageRepository.findByMsgId(msgId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Message not found"));
        assertCanDelete(userId, message);
        Map<String, Object> meta = new HashMap<>();
        meta.put("msgId", msgId);
        meta.put("chatType", message.getChatType());
        meta.put("toId", message.getToId());
        meta.put("fromUserId", message.getFromUserId());
        readStatusRepository.deleteByMsgId(msgId);
        messageRepository.deleteByMsgId(msgId);
        return meta;
    }

    public List<Message> getHistory(Long userId, MessageHistoryDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = Math.min(dto.getPageSize() != null ? dto.getPageSize() : AppConstants.DEFAULT_PAGE_SIZE, AppConstants.MAX_PAGE_SIZE);
        return messageRepository.findAll(PageRequest.of(page - 1, pageSize)).getContent();
    }

    public Map<String, Object> searchMessages(Long userId, SearchMessageDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = Math.min(dto.getPageSize() != null ? dto.getPageSize() : AppConstants.DEFAULT_PAGE_SIZE, AppConstants.MAX_PAGE_SIZE);
        List<Message> items = messageRepository.findAll().stream()
                .filter(m -> m.getContent() != null && m.getContent().contains(dto.getKeyword()))
                .limit(pageSize)
                .toList();
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("total", items.size());
        result.put("page", page);
        result.put("pageSize", pageSize);
        return result;
    }

    public List<Message> getOfflineMessages(Long userId) {
        return messageRepository.findAll().stream()
                .filter(m -> m.getToId().equals(String.valueOf(userId)) && m.getStatus() == MsgStatus.SENT)
                .limit(100)
                .toList();
    }

    public Map<String, Object> clearPrivateChatWithFriend(Long userId, String peerId) {
        if (!friendService.areFriends(userId, Long.parseLong(peerId))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not friends");
        }
        messageRepository.findAll().stream()
                .filter(m -> m.getChatType() == ChatType.PRIVATE)
                .forEach(m -> messageRepository.delete(m));
        return Map.of("ok", true);
    }

    public Map<String, Object> clearGroupChatAsOwner(Long userId, String groupId) {
        Long gid = Long.parseLong(groupId);
        if (!groupService.isMember(gid, userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not group member");
        }
        messageRepository.findAll().stream()
                .filter(m -> m.getChatType() == ChatType.GROUP && m.getToId().equals(groupId))
                .forEach(m -> messageRepository.delete(m));
        return Map.of("ok", true);
    }

    public Map<String, Object> markAsRead(Long userId, List<String> msgIds) {
        List<MessageReadStatus> statuses = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (String msgId : msgIds) {
            statuses.add(MessageReadStatus.builder().msgId(msgId).userId(userId).readAt(now).build());
        }
        readStatusRepository.saveAll(statuses);
        return Map.of("ok", true, "count", statuses.size());
    }

    private Message tryReturnExistingByClientMsgId(SendMessageDto dto) {
        if (dto.getClientMsgId() == null || dto.getClientMsgId().isBlank()) return null;
        String cached = redisTemplate.opsForValue().get(RedisKeys.MSG_DEDUP + dto.getClientMsgId());
        if (cached != null) {
            return messageRepository.findByMsgId(cached).orElse(null);
        }
        return messageRepository.findByClientMsgId(dto.getClientMsgId()).orElse(null);
    }

    private void assertCanDelete(Long userId, Message message) {
        if (message.getChatType() == ChatType.PRIVATE) {
            boolean isSender = message.getFromUserId().equals(userId);
            boolean isPeer = message.getToId().equals(String.valueOf(userId));
            if (!isSender && !isPeer) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Cannot delete message");
            }
        } else if (message.getChatType() == ChatType.GROUP) {
            Long groupId = Long.parseLong(message.getToId());
            if (!groupService.isMember(groupId, userId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Not group member");
            }
        }
    }
}
