package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.ChatType;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ChatTypeConverter extends StringValueEnumConverter<ChatType> {
    public ChatTypeConverter() {
        super(ChatType.class);
    }
}