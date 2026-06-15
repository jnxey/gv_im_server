package com.gvchat.im.domain.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gvchat.im.domain.entity.SystemConfig;
import com.gvchat.im.domain.repository.SystemConfigRepository;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AppConfigService {
    private final SystemConfigRepository systemConfigRepository;
    private final ObjectMapper objectMapper;

private final Map<String, String> cache = new ConcurrentHashMap<>();
    private volatile long lastLoadTime = 0;
    private static final long CACHE_TTL_MS = 30_000;

    @PostConstruct
    public void init() { reload(); }

    public void reload() {
        cache.clear();
        for (SystemConfig row : systemConfigRepository.findAll()) {
            cache.put(row.getConfigKey(), row.getConfigValue());
        }
        lastLoadTime = System.currentTimeMillis();
    }

    public String getRaw(String key) {
        ensureFresh();
        return cache.getOrDefault(key, "");
    }

    public boolean getBool(String key) {
        String raw = getRaw(key);
        return "true".equalsIgnoreCase(raw) || "1".equals(raw);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        String raw = getRaw(key);
        if (raw.isBlank()) return (T) raw;
        try {
            return (T) objectMapper.readValue(raw, Object.class);
        } catch (Exception e) {
            return (T) (Object) raw;
        }
    }

    private void ensureFresh() {
        if (System.currentTimeMillis() - lastLoadTime > CACHE_TTL_MS) {
            reload();
        }
    }
}
