package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AdminListAppReleasesDto;
import com.gvchat.im.common.dto.AppUpdateCheckQueryDto;
import com.gvchat.im.common.dto.CreateAppReleaseDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.dto.UpdateAppReleaseDto;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.AppRelease;
import com.gvchat.im.domain.repository.AppReleaseRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AppReleaseService {
    private final AppReleaseRepository appReleaseRepository;

public Map<String, Object> checkUpdate(AppUpdateCheckQueryDto dto) {
        AppRelease latest = appReleaseRepository
                .findFirstByPlatformAndPublishedTrueOrderByVersionCodeDesc(dto.getPlatform())
                .orElse(null);
        Map<String, Object> result = new HashMap<>();
        result.put("hasUpdate", false);
        if (latest == null || dto.getVersionCode() >= latest.getVersionCode()) {
            return result;
        }
        result.put("hasUpdate", true);
        result.put("versionName", latest.getVersionName());
        result.put("versionCode", latest.getVersionCode());
        result.put("forceUpdate", Boolean.TRUE.equals(latest.getForceUpdate())
                || (latest.getMinSupportedVersionCode() != null && dto.getVersionCode() < latest.getMinSupportedVersionCode()));
        result.put("downloadUrl", latest.getDownloadUrl());
        result.put("storeUrl", latest.getStoreUrl());
        result.put("releaseNotes", latest.getReleaseNotes());
        return result;
    }

    public AppRelease create(CreateAppReleaseDto dto) {
        if (appReleaseRepository.existsByPlatformAndVersionCode(dto.getPlatform(), dto.getVersionCode())) {
            throw new ApiException(HttpStatus.CONFLICT, "Version exists");
        }
        AppRelease release = AppRelease.builder()
                .platform(dto.getPlatform()).versionName(dto.getVersionName())
                .versionCode(dto.getVersionCode()).minSupportedVersionCode(dto.getMinSupportedVersionCode())
                .forceUpdate(dto.getForceUpdate() != null ? dto.getForceUpdate() : false)
                .downloadUrl(dto.getDownloadUrl() != null ? dto.getDownloadUrl() : "")
                .storeUrl(dto.getStoreUrl() != null ? dto.getStoreUrl() : "")
                .releaseNotes(dto.getReleaseNotes())
                .published(dto.getPublished() != null ? dto.getPublished() : false)
                .publishedAt(dto.getPublished() != null && dto.getPublished() ? LocalDateTime.now() : null)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now()).build();
        return appReleaseRepository.save(release);
    }

    public AppRelease update(Integer id, UpdateAppReleaseDto dto) {
        AppRelease release = appReleaseRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Release not found"));
        if (dto.getPlatform() != null) release.setPlatform(dto.getPlatform());
        if (dto.getVersionName() != null) release.setVersionName(dto.getVersionName());
        if (dto.getVersionCode() != null) release.setVersionCode(dto.getVersionCode());
        if (dto.getMinSupportedVersionCode() != null) release.setMinSupportedVersionCode(dto.getMinSupportedVersionCode());
        if (dto.getForceUpdate() != null) release.setForceUpdate(dto.getForceUpdate());
        if (dto.getDownloadUrl() != null) release.setDownloadUrl(dto.getDownloadUrl());
        if (dto.getStoreUrl() != null) release.setStoreUrl(dto.getStoreUrl());
        if (dto.getReleaseNotes() != null) release.setReleaseNotes(dto.getReleaseNotes());
        if (dto.getPublished() != null) {
            release.setPublished(dto.getPublished());
            if (dto.getPublished()) release.setPublishedAt(LocalDateTime.now());
        }
        release.setUpdatedAt(LocalDateTime.now());
        return appReleaseRepository.save(release);
    }

    public PageResult<AppRelease> list(AdminListAppReleasesDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20;
        Page<AppRelease> result = dto.getPlatform() != null
                ? appReleaseRepository.findByPlatform(dto.getPlatform(), PageRequest.of(page - 1, pageSize))
                : appReleaseRepository.findAll(PageRequest.of(page - 1, pageSize));
        return PageResult.<AppRelease>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }
}
