package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.AppPlatform;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AppPlatformConverter extends StringValueEnumConverter<AppPlatform> {
    public AppPlatformConverter() {
        super(AppPlatform.class);
    }
}