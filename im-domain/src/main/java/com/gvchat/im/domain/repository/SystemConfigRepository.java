package com.gvchat.im.domain.repository;

import com.gvchat.im.domain.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Integer> {
    java.util.Optional<SystemConfig> findByConfigKey(String configKey);
}
