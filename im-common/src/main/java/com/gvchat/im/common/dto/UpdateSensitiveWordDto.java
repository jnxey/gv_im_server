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
public class UpdateSensitiveWordDto {
    private String word;
    private com.gvchat.im.common.enums.SensitiveWordCategory category;
    private com.gvchat.im.common.enums.SensitiveWordLevel level;
    private Boolean enabled;
}
