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
public class AdminListUsersDto {
    private String username;
    private String keyword;
    private com.gvchat.im.common.enums.UserStatus status;
    private Integer page;
    private Integer pageSize;
}
