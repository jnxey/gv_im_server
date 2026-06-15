package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.UserStatus;
import jakarta.persistence.Converter;

@Converter
public class UserStatusConverter extends StringValueEnumConverter<UserStatus> {
    public UserStatusConverter() {
        super(UserStatus.class);
    }
}
