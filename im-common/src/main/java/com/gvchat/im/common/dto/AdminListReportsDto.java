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
public class AdminListReportsDto {
    private com.gvchat.im.common.enums.ReportStatus status;
    private Integer page;
    private Integer pageSize;
}
