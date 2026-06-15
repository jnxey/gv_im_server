package com.gvchat.im.domain.entity;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "miniapp_services")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MiniappServiceItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "type_id", nullable = false)
    private Integer typeId;
    @Column(nullable = false, length = 128)
    private String name;
    @Column(nullable = false, length = 1024)
    private String link;
    @Column(nullable = false, length = 2000)
    private String introduction;
    @Column(length = 512)
    private String icon;
    @Column(nullable = false)
    private Boolean status;
    @Column(name = "is_top")
    private Boolean isTop;
    @Column(name = "sort_order")
    private Integer sortOrder;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}
