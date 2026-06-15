package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.GroupRole;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GroupRoleConverter extends StringValueEnumConverter<GroupRole> {
    public GroupRoleConverter() {
        super(GroupRole.class);
    }
}