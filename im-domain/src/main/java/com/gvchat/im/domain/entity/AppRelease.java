package com.gvchat.im.domain.entity;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_releases")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppRelease {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.AppPlatform platform;
    @Column(name = "version_name", nullable = false, length = 32)
    private String versionName;
    @Column(name = "version_code", nullable = false)
    private Integer versionCode;
    @Column(name = "min_supported_version_code")
    private Integer minSupportedVersionCode;
    @Column(name = "force_update")
    private Boolean forceUpdate;
    @Column(name = "download_url", length = 1024)
    private String downloadUrl;
    @Column(name = "store_url", length = 1024)
    private String storeUrl;
    @Column(name = "release_notes", nullable = false, columnDefinition = "TEXT")
    private String releaseNotes;
    @Column(nullable = false)
    private Boolean published;
    @Column(name = "published_at")
    private java.time.LocalDateTime publishedAt;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}
