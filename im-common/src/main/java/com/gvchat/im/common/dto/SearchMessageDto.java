package com.gvchat.im.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class SearchMessageDto {
    @NotBlank
    private String keyword;
    private String peerId;
    private com.gvchat.im.common.enums.ChatType chatType;
    private com.gvchat.im.common.enums.MsgType msgType;
    private String beforeMsgId;
    private Integer page;
    private Integer pageSize;
}
