package com.gvchat.im.common.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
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
