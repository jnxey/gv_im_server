package com.gvchat.im.infrastructure.push;

import com.gvchat.im.common.enums.PushProvider;

public interface PushSender {
    PushProvider provider();
    void send(String token, PushNotification notification);
}
