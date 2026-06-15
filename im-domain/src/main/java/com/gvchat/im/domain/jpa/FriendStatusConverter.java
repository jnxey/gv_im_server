package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.FriendStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FriendStatusConverter extends StringValueEnumConverter<FriendStatus> {
    public FriendStatusConverter() {
        super(FriendStatus.class);
    }
}