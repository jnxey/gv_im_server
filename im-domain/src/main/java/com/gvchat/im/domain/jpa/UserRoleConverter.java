package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.UserRole;
import jakarta.persistence.Converter;

@Converter
public class UserRoleConverter extends StringValueEnumConverter<UserRole> {
    public UserRoleConverter() {
        super(UserRole.class);
    }
}
