package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.MsgType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MsgTypeConverter extends StringValueEnumConverter<MsgType> {
    public MsgTypeConverter() {
        super(MsgType.class);
    }
}