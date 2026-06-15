package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.SensitiveWordLevel;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SensitiveWordLevelConverter extends StringValueEnumConverter<SensitiveWordLevel> {
    public SensitiveWordLevelConverter() {
        super(SensitiveWordLevel.class);
    }
}