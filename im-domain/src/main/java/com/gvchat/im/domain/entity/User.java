package com.gvchat.im.domain.entity;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.gvchat.im.common.enums.UserRole;
import com.gvchat.im.common.enums.UserStatus;
import com.gvchat.im.domain.jpa.UserRoleConverter;
import com.gvchat.im.domain.jpa.UserStatusConverter;
import jakarta.persistence.Convert;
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
@Table(name = "users")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 64)
    private String username;
    @Column(nullable = false, length = 128)
    private String nickname;
    @Column(length = 512)
    private String avatar;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(nullable = false, length = 256)
    private String password;
    @Column(length = 256)
    private String email;
    @Column(length = 32)
    private String phone;
    @Column(nullable = false, length = 512)
    private String signature;
    @Convert(converter = UserStatusConverter.class)
    @Column(columnDefinition = "enum('active','disabled')")
    private UserStatus status;
    @Convert(converter = UserRoleConverter.class)
    @Column(columnDefinition = "enum('user','admin')")
    private UserRole role;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}
