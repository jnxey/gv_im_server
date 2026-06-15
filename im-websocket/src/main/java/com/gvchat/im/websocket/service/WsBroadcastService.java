package com.gvchat.im.websocket.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gvchat.im.websocket.broadcast.RedisClusterBroadcast;
import com.gvchat.im.websocket.util.WsRoomUtil;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Service
public class WsBroadcastService {
    private final RedisClusterBroadcast redisClusterBroadcast;
    private final ObjectMapper objectMapper;

    public WsBroadcastService(RedisClusterBroadcast redisClusterBroadcast, ObjectMapper objectMapper) {
        this.redisClusterBroadcast = redisClusterBroadcast;
        this.objectMapper = objectMapper;
    }

    public void sendToUser(long userId, String event, Map<String, Object> data) {
        sendToRoom(WsRoomUtil.userRoom(userId), event, data, null);
    }

    public void sendToGroup(long groupId, String event, Map<String, Object> data, WebSocketSession exclude) {
        sendToRoom(WsRoomUtil.groupRoom(groupId), event, data, exclude);
    }

    public void broadcastAll(String event, Map<String, Object> data) {
        sendToRoom("*", event, data, null);
    }

    public void sendToSession(WebSocketSession session, String event, Map<String, Object> data) {
        try {
            Map<String, Object> frame = new HashMap<>();
            frame.put("event", event);
            if (data != null) {
                frame.put("data", data);
            }
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(frame)));
        } catch (Exception ignored) {
        }
    }

    public void sendToRoom(String room, String event, Map<String, Object> data, WebSocketSession exclude) {
        try {
            Map<String, Object> pub = new HashMap<>();
            pub.put("room", room);
            pub.put("event", event);
            pub.put("data", data);
            if (exclude != null) {
                pub.put("excludeSessionId", exclude.getId());
            }
            redisClusterBroadcast.publish(pub);
        } catch (Exception ignored) {
        }
    }
}
