package com.gvchat.im.websocket.session;

import com.gvchat.im.websocket.util.WsRoomUtil;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

@Component
public class SessionRegistry {
    private final Map<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();
    private final Map<Long, Set<WebSocketSession>> groupSessions = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionUsers = new ConcurrentHashMap<>();
    private final Map<String, Set<Long>> sessionGroups = new ConcurrentHashMap<>();

    public void register(Long userId, WebSocketSession session) {
        userSessions.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(session);
        sessionUsers.put(session.getId(), userId);
    }

    public void joinGroup(Long groupId, WebSocketSession session) {
        groupSessions.computeIfAbsent(groupId, k -> ConcurrentHashMap.newKeySet()).add(session);
        sessionGroups.computeIfAbsent(session.getId(), k -> ConcurrentHashMap.newKeySet()).add(groupId);
    }

    public void leaveGroup(Long groupId, WebSocketSession session) {
        Set<WebSocketSession> sessions = groupSessions.get(groupId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                groupSessions.remove(groupId);
            }
        }
        Set<Long> groups = sessionGroups.get(session.getId());
        if (groups != null) {
            groups.remove(groupId);
        }
    }

    public void unregister(WebSocketSession session) {
        Long userId = sessionUsers.remove(session.getId());
        if (userId != null) {
            Set<WebSocketSession> sessions = userSessions.get(userId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    userSessions.remove(userId);
                }
            }
        }
        Set<Long> groups = sessionGroups.remove(session.getId());
        if (groups != null) {
            for (Long groupId : groups) {
                Set<WebSocketSession> gs = groupSessions.get(groupId);
                if (gs != null) {
                    gs.remove(session);
                    if (gs.isEmpty()) {
                        groupSessions.remove(groupId);
                    }
                }
            }
        }
    }

    public Set<WebSocketSession> getUserSessions(Long userId) {
        return userSessions.getOrDefault(userId, Set.of());
    }

    public Set<WebSocketSession> getGroupSessions(Long groupId) {
        return groupSessions.getOrDefault(groupId, Set.of());
    }

    public Set<WebSocketSession> resolveRoomSessions(String room) {
        if ("*".equals(room)) {
            Set<WebSocketSession> all = new HashSet<>();
            userSessions.values().forEach(all::addAll);
            return all;
        }
        if (room.startsWith("user:")) {
            try {
                long userId = Long.parseLong(room.substring(5));
                return getUserSessions(userId);
            } catch (NumberFormatException e) {
                return Set.of();
            }
        }
        if (room.startsWith("group:")) {
            try {
                long groupId = Long.parseLong(room.substring(6));
                return getGroupSessions(groupId);
            } catch (NumberFormatException e) {
                return Set.of();
            }
        }
        return Set.of();
    }

    public Long getUserId(WebSocketSession session) {
        return sessionUsers.get(session.getId());
    }

    public Set<Long> getSessionGroupIds(WebSocketSession session) {
        return sessionGroups.getOrDefault(session.getId(), Collections.emptySet());
    }

    public void joinUserRoom(Long userId, WebSocketSession session) {
        register(userId, session);
    }

    public String userRoom(long userId) {
        return WsRoomUtil.userRoom(userId);
    }
}
