package com.gvchat.im.common.port;

import java.util.Map;

public interface ImNotificationPort {
    void sendToUser(long userId, String event, Map<String, Object> data);
    void sendToGroup(long groupId, String event, Map<String, Object> data);
    void broadcast(String event, Map<String, Object> data);
}
