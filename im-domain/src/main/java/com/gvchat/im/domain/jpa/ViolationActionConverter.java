package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.ViolationAction;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ViolationActionConverter extends StringValueEnumConverter<ViolationAction> {
    public ViolationActionConverter() {
        super(ViolationAction.class);
    }
}