package com.gvchat.im.common.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAppReleaseDto {
    private com.gvchat.im.common.enums.AppPlatform platform;
    private String versionName;
    private Integer versionCode;
    private Integer minSupportedVersionCode;
    private Boolean forceUpdate;
    private String downloadUrl;
    private String storeUrl;
    private String releaseNotes;
    private Boolean published;
}
