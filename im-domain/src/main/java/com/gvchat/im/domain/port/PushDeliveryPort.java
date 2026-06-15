package com.gvchat.im.domain.port;

import java.util.List;
import java.util.Map;

public interface PushDeliveryPort {
    void pushToUser(long userId, String title, String body, Map<String, String> data);
    void pushToUsers(List<Long> userIds, String title, String body, Map<String, String> data);
}
