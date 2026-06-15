package com.gvchat.im.domain.jpa;

import com.gvchat.im.common.enums.FriendRequestStatus;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FriendRequestStatusConverter extends StringValueEnumConverter<FriendRequestStatus> {
    public FriendRequestStatusConverter() {
        super(FriendRequestStatus.class);
    }
}