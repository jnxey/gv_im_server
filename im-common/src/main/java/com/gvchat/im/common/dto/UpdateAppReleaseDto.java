package com.gvchat.im.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
