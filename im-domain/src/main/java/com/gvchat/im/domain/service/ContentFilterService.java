package com.gvchat.im.domain.service;

import com.gvchat.im.common.enums.SensitiveWordLevel;
import com.gvchat.im.domain.entity.SensitiveWord;
import com.gvchat.im.domain.repository.SensitiveWordRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ContentFilterService {
    private final SensitiveWordRepository sensitiveWordRepository;

private volatile List<SensitiveWord> cache = List.of();
    private volatile long cacheTime = 0;
    private static final long CACHE_TTL_MS = 30_000;

    public Map<String, Object> filter(String content) {
        ensureCache();
        String filtered = content;
        SensitiveWordLevel maxLevel = null;
        for (SensitiveWord word : cache) {
            if (filtered.contains(word.getWord())) {
                filtered = filtered.replace(word.getWord(), "***");
                if (maxLevel == null || word.getLevel().ordinal() > maxLevel.ordinal()) {
                    maxLevel = word.getLevel();
                }
            }
        }
        return Map.of("content", filtered, "hit", maxLevel != null, "level", maxLevel);
    }

    private void ensureCache() {
        if (System.currentTimeMillis() - cacheTime > CACHE_TTL_MS) {
            cache = sensitiveWordRepository.findByEnabledTrue();
            cacheTime = System.currentTimeMillis();
        }
    }
}
