package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.MsgStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MsgStatusConverter extends StringValueEnumConverter<MsgStatus> {
    public MsgStatusConverter() {
        super(MsgStatus.class);
    }
}