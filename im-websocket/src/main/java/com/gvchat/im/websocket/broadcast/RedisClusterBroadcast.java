package com.gvchat.im.websocket.broadcast;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gvchat.im.common.constant.RedisKeys;
import com.gvchat.im.websocket.session.SessionRegistry;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class RedisClusterBroadcast implements MessageListener {
    private final StringRedisTemplate redisTemplate;
    private final RedisMessageListenerContainer listenerContainer;
    private final SessionRegistry sessionRegistry;
    private final ObjectMapper objectMapper;

    public RedisClusterBroadcast(StringRedisTemplate redisTemplate,
                                 RedisMessageListenerContainer listenerContainer,
                                 SessionRegistry sessionRegistry,
                                 ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.listenerContainer = listenerContainer;
        this.sessionRegistry = sessionRegistry;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void subscribe() {
        listenerContainer.addMessageListener(this, new ChannelTopic(RedisKeys.WS_BROADCAST));
    }

    public void publish(Map<String, Object> payload) throws Exception {
        redisTemplate.convertAndSend(RedisKeys.WS_BROADCAST, objectMapper.writeValueAsString(payload));
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = objectMapper.readValue(message.getBody(), Map.class);
            String room = String.valueOf(payload.get("room"));
            String event = String.valueOf(payload.get("event"));
            @SuppressWarnings("unchecked")
            Map<String, Object> data = payload.get("data") instanceof Map
                    ? (Map<String, Object>) payload.get("data") : Map.of();
            String excludeSessionId = payload.get("excludeSessionId") != null
                    ? String.valueOf(payload.get("excludeSessionId")) : null;

            Map<String, Object> frame = new HashMap<>();
            frame.put("event", event);
            frame.put("data", data);
            String text = objectMapper.writeValueAsString(frame);

            Set<WebSocketSession> targets = sessionRegistry.resolveRoomSessions(room);
            for (WebSocketSession session : targets) {
                if (excludeSessionId != null && excludeSessionId.equals(session.getId())) {
                    continue;
                }
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(text));
                }
            }
        } catch (Exception ignored) {
        }
    }
}
