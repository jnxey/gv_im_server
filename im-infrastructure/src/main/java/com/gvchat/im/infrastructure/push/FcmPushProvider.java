package com.gvchat.im.infrastructure.push;

import com.gvchat.im.common.enums.PushProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class FcmPushProvider implements PushSender {
    private static final Logger log = LoggerFactory.getLogger(FcmPushProvider.class);

    @Override
    public PushProvider provider() {
        return PushProvider.FCM;
    }

    @Override
    public void send(String token, PushNotification notification) {
        log.debug("Push via FCM to token={} title={}", token, notification.getTitle());
        // integrate with FCM SDK in production
    }
}
