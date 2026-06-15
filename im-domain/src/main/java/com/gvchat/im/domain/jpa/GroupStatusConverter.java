package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.GroupStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class GroupStatusConverter extends StringValueEnumConverter<GroupStatus> {
    public GroupStatusConverter() {
        super(GroupStatus.class);
    }
}