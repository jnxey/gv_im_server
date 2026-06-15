package com.gvchat.im.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RtcService {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

private static final String CALL_PREFIX = "im:rtc:call:";
    private static final String PENDING_INCOMING_PREFIX = "im:rtc:pending_incoming:";
    private static final String USER_CALL_PREFIX = "im:rtc:user_call:";
    private static final Duration CALL_TTL = Duration.ofSeconds(120);

    public void setPendingIncoming(Long calleeId, Map<String, Object> body) throws Exception {
        redisTemplate.opsForValue().set(pendingKey(calleeId), objectMapper.writeValueAsString(body), CALL_TTL);
    }

    public Map<String, Object> getPendingIncoming(Long calleeId) throws Exception {
        String raw = redisTemplate.opsForValue().get(pendingKey(calleeId));
        if (raw == null) return null;
        return objectMapper.readValue(raw, Map.class);
    }

    public void clearPendingIncoming(Long calleeId) {
        redisTemplate.delete(pendingKey(calleeId));
    }

    public void setUserInCall(Long userId, String callId) {
        redisTemplate.opsForValue().set(userCallKey(userId), callId, CALL_TTL);
    }

    public void clearUserInCall(Long userId) {
        redisTemplate.delete(userCallKey(userId));
    }

    public String getUserCallId(Long userId) {
        return redisTemplate.opsForValue().get(userCallKey(userId));
    }

    public String newCallId() {
        return UUID.randomUUID().toString();
    }

    public void saveCallMeta(String callId, Map<String, Object> meta) throws Exception {
        redisTemplate.opsForValue().set(CALL_PREFIX + callId, objectMapper.writeValueAsString(meta), CALL_TTL);
    }

    public Map<String, Object> getCallMeta(String callId) throws Exception {
        String raw = redisTemplate.opsForValue().get(CALL_PREFIX + callId);
        if (raw == null) return null;
        return objectMapper.readValue(raw, Map.class);
    }

    public void deleteCallMeta(String callId) {
        redisTemplate.delete(CALL_PREFIX + callId);
    }

    private String pendingKey(Long userId) { return PENDING_INCOMING_PREFIX + userId; }
    private String userCallKey(Long userId) { return USER_CALL_PREFIX + userId; }
}
