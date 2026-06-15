package com.gvchat.im.infrastructure.push;

import com.gvchat.im.common.enums.PushProvider;
import com.gvchat.im.common.exception.ApiException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class PushProviderRegistry {
    private final Map<PushProvider, PushSender> providers = new EnumMap<>(PushProvider.class);

    public PushProviderRegistry(List<PushSender> providerList) {
        for (PushSender p : providerList) {
            providers.put(p.provider(), p);
        }
    }

    public PushSender getProvider(PushProvider provider) {
        PushSender impl = providers.get(provider);
        if (impl == null) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Push provider not configured: " + provider);
        }
        return impl;
    }
}
