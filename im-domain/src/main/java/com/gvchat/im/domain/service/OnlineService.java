package com.gvchat.im.domain.service;

import com.gvchat.im.common.constant.RedisKeys;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OnlineService {
    private final StringRedisTemplate redisTemplate;

public void userOnline(Long userId, String socketId) {
        String userKey = RedisKeys.USER_SOCKETS + userId;
        String socketKey = RedisKeys.SOCKET_USER + socketId;
        redisTemplate.opsForSet().add(userKey, socketId);
        redisTemplate.opsForValue().set(socketKey, String.valueOf(userId));
        redisTemplate.opsForSet().add(RedisKeys.ONLINE_SET, String.valueOf(userId));
    }

    public boolean userOffline(Long userId, String socketId) {
        String userKey = RedisKeys.USER_SOCKETS + userId;
        String socketKey = RedisKeys.SOCKET_USER + socketId;
        redisTemplate.opsForSet().remove(userKey, socketId);
        redisTemplate.delete(socketKey);
        Long remaining = redisTemplate.opsForSet().size(userKey);
        if (remaining == null || remaining == 0) {
            redisTemplate.opsForSet().remove(RedisKeys.ONLINE_SET, String.valueOf(userId));
            return true;
        }
        return false;
    }

    public List<String> getUserSockets(Long userId) {
        Set<String> members = redisTemplate.opsForSet().members(RedisKeys.USER_SOCKETS + userId);
        return members != null ? members.stream().toList() : List.of();
    }

    public boolean isOnline(Long userId) {
        Boolean member = redisTemplate.opsForSet().isMember(RedisKeys.ONLINE_SET, String.valueOf(userId));
        return Boolean.TRUE.equals(member);
    }

    public List<Long> getOnlineUsers() {
        Set<String> members = redisTemplate.opsForSet().members(RedisKeys.ONLINE_SET);
        if (members == null) return List.of();
        return members.stream().map(Long::parseLong).collect(Collectors.toList());
    }

    public Long getUserBySocket(String socketId) {
        String userId = redisTemplate.opsForValue().get(RedisKeys.SOCKET_USER + socketId);
        return userId != null ? Long.parseLong(userId) : null;
    }
}
