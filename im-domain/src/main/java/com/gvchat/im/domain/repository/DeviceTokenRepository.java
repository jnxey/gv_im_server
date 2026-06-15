package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Integer> {
    java.util.List<DeviceToken> findByUserIdAndEnabledTrue(Long userId);
    java.util.List<DeviceToken> findByUserIdInAndEnabledTrue(java.util.Collection<Long> userIds);
    java.util.Optional<DeviceToken> findByUserIdAndDeviceId(Long userId, String deviceId);
    java.util.Optional<DeviceToken> findByUserIdAndPushProviderAndToken(Long userId, com.gvchat.im.common.enums.PushProvider pushProvider, String token);
    java.util.Optional<DeviceToken> findByPushProviderAndToken(com.gvchat.im.common.enums.PushProvider pushProvider, String token);
}
