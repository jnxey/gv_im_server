package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.SensitiveWordCategory;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class SensitiveWordCategoryConverter extends StringValueEnumConverter<SensitiveWordCategory> {
    public SensitiveWordCategoryConverter() {
        super(SensitiveWordCategory.class);
    }
}