package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.AppRelease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppReleaseRepository extends JpaRepository<AppRelease, Integer> {
    java.util.Optional<AppRelease> findFirstByPlatformAndPublishedTrueOrderByVersionCodeDesc(com.gvchat.im.common.enums.AppPlatform platform);
    boolean existsByPlatformAndVersionCode(com.gvchat.im.common.enums.AppPlatform platform, Integer versionCode);
    org.springframework.data.domain.Page<AppRelease> findByPlatform(com.gvchat.im.common.enums.AppPlatform platform, org.springframework.data.domain.Pageable pageable);
}
