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
public class UpdateMiniappServiceItemDto {
    private Integer typeId;
    private String name;
    private String link;
    private String introduction;
    private String icon;
    private Integer status;
    private Integer isTop;
    private Integer sortOrder;
}
