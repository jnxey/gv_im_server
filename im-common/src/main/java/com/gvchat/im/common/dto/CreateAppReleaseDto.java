package com.gvchat.im.common.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class CreateAppReleaseDto {
    @NotNull
    private com.gvchat.im.common.enums.AppPlatform platform;
    @NotBlank
    private String versionName;
    @NotNull
    private Integer versionCode;
    private Integer minSupportedVersionCode;
    private Boolean forceUpdate;
    private String downloadUrl;
    private String storeUrl;
    @NotBlank
    private String releaseNotes;
    private Boolean published;
}
