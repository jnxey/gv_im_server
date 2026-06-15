package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.RegisterDeviceTokenDto;
import com.gvchat.im.common.dto.RemoveDeviceTokenDto;
import com.gvchat.im.common.enums.PushProvider;
import com.gvchat.im.domain.entity.DeviceToken;
import com.gvchat.im.domain.repository.DeviceTokenRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceTokenService {
    private final DeviceTokenRepository deviceTokenRepository;

public DeviceToken registerToken(Long userId, RegisterDeviceTokenDto dto) {
        PushProvider provider = dto.getPushProvider() != null ? dto.getPushProvider() : PushProvider.FCM;
        DeviceToken existing = deviceTokenRepository.findByUserIdAndPushProviderAndToken(userId, provider, dto.getToken()).orElse(null);
        if (existing != null) {
            existing.setEnabled(true);
            existing.setPlatform(dto.getPlatform());
            existing.setDeviceId(dto.getDeviceId());
            existing.setUpdatedAt(LocalDateTime.now());
            return deviceTokenRepository.save(existing);
        }
        DeviceToken token = DeviceToken.builder()
                .userId(userId).token(dto.getToken()).pushProvider(provider)
                .platform(dto.getPlatform()).deviceId(dto.getDeviceId())
                .enabled(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        return deviceTokenRepository.save(token);
    }

    public void removeToken(Long userId, RemoveDeviceTokenDto dto) {
        PushProvider provider = dto.getPushProvider() != null ? dto.getPushProvider() : PushProvider.FCM;
        deviceTokenRepository.findByUserIdAndPushProviderAndToken(userId, provider, dto.getToken())
                .ifPresent(t -> { t.setEnabled(false); t.setUpdatedAt(LocalDateTime.now()); deviceTokenRepository.save(t); });
    }

    public List<DeviceToken> getTokensForUser(Long userId) {
        return deviceTokenRepository.findByUserIdAndEnabledTrue(userId);
    }

    public List<DeviceToken> getTokensForUsers(Collection<Long> userIds) {
        return deviceTokenRepository.findByUserIdInAndEnabledTrue(userIds);
    }
}
