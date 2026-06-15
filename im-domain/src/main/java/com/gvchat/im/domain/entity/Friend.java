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
@Table(name = "friends")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Friend {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "friend_id", nullable = false)
    private Long friendId;
    @Column(nullable = false, length = 128)
    private String remark;
    @Column(name = "group_name", nullable = false, length = 64)
    private String groupName;
    @jakarta.persistence.Enumerated(jakarta.persistence.EnumType.STRING)
    private com.gvchat.im.common.enums.FriendStatus status;
    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;
}
