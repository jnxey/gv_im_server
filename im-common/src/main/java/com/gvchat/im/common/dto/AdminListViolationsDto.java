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
public class AdminListViolationsDto {
    private com.gvchat.im.common.enums.ViolationAction action;
    private Long userId;
    private Integer page;
    private Integer pageSize;
}
