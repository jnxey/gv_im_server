package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.BatchUpdateConfigDto;
import com.gvchat.im.common.dto.UpdateConfigDto;
import com.gvchat.im.domain.entity.SystemConfig;
import com.gvchat.im.domain.repository.SystemConfigRepository;
import com.gvchat.im.domain.service.AppConfigService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminConfigService {
    private final SystemConfigRepository systemConfigRepository;
    private final AppConfigService appConfigService;

public List<SystemConfig> listAll() {
        return systemConfigRepository.findAll();
    }

    public SystemConfig upsert(UpdateConfigDto dto) {
        SystemConfig config = systemConfigRepository.findByConfigKey(dto.getConfigKey())
                .orElse(SystemConfig.builder()
                        .configKey(dto.getConfigKey()).configGroup("default")
                        .description(dto.getDescription() != null ? dto.getDescription() : "")
                        .createdAt(LocalDateTime.now()).build());
        config.setConfigValue(dto.getConfigValue());
        if (dto.getDescription() != null) config.setDescription(dto.getDescription());
        config.setUpdatedAt(LocalDateTime.now());
        SystemConfig saved = systemConfigRepository.save(config);
        appConfigService.reload();
        return saved;
    }

    public Map<String, Object> batchUpdate(BatchUpdateConfigDto dto) {
        for (UpdateConfigDto item : dto.getConfigs()) {
            upsert(item);
        }
        return Map.of("ok", true, "count", dto.getConfigs().size());
    }
}
