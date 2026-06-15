package com.gvchat.im.domain.entity;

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
@Table(name = "device_tokens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(nullable = false, length = 512)
    private String token;
    @Column(name = "push_provider")
    private com.gvchat.im.common.enums.PushProvider pushProvider;
    private com.gvchat.im.common.enums.ClientPlatform platform;
    @Column(name = "device_id", length = 128)
    private String deviceId;
    @Column(nullable = false)
    private Boolean enabled;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}
