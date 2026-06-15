package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.ClientPlatform;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ClientPlatformConverter extends StringValueEnumConverter<ClientPlatform> {
    public ClientPlatformConverter() {
        super(ClientPlatform.class);
    }
}