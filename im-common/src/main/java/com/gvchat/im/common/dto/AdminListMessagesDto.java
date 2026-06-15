package com.gvchat.im.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminListMessagesDto {
    private String keyword;
    private com.gvchat.im.common.enums.ChatType chatType;
    private com.gvchat.im.common.enums.MsgType msgType;
    private com.gvchat.im.common.enums.MsgStatus status;
    private Long fromUserId;
    private Integer page;
    private Integer pageSize;
}
