package com.gvchat.im.websocket.util;

public final class WsRoomUtil {
    private WsRoomUtil() {}

    public static String userRoom(long userId) {
        return "user:" + userId;
    }

    public static String userRoom(String userId) {
        return "user:" + userId.trim();
    }

    public static String groupRoom(long groupId) {
        return "group:" + groupId;
    }

    public static String groupRoom(String groupId) {
        return "group:" + groupId.trim();
    }
}
