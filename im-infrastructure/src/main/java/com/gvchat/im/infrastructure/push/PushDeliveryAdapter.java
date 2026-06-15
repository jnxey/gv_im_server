package com.gvchat.im.infrastructure.push;

import com.gvchat.im.domain.entity.DeviceToken;
import com.gvchat.im.domain.port.PushDeliveryPort;
import com.gvchat.im.domain.service.DeviceTokenService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PushDeliveryAdapter implements PushDeliveryPort {
    private final PushProviderRegistry pushProviderRegistry;
    private final DeviceTokenService deviceTokenService;

    public PushDeliveryAdapter(PushProviderRegistry pushProviderRegistry, DeviceTokenService deviceTokenService) {
        this.pushProviderRegistry = pushProviderRegistry;
        this.deviceTokenService = deviceTokenService;
    }

    @Override
    public void pushToUser(long userId, String title, String body, Map<String, String> data) {
        List<DeviceToken> devices = deviceTokenService.getTokensForUser(userId);
        dispatch(devices, title, body, data);
    }

    @Override
    public void pushToUsers(List<Long> userIds, String title, String body, Map<String, String> data) {
        List<DeviceToken> devices = deviceTokenService.getTokensForUsers(userIds);
        dispatch(devices, title, body, data);
    }

    private void dispatch(List<DeviceToken> devices, String title, String body, Map<String, String> data) {
        PushNotification notification = PushNotification.builder().title(title).body(body).data(data).build();
        for (DeviceToken device : devices) {
            pushProviderRegistry.getProvider(device.getPushProvider()).send(device.getToken(), notification);
        }
    }
}
