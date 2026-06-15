package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.PointEntryType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PointEntryTypeConverter extends StringValueEnumConverter<PointEntryType> {
    public PointEntryTypeConverter() {
        super(PointEntryType.class);
    }
}