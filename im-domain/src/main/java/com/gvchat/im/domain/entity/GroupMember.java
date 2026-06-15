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
@Table(name = "group_members")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "group_id", nullable = false)
    private Long groupId;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    private com.gvchat.im.common.enums.GroupRole role;
    @Column(nullable = false, length = 128)
    private String nickname;
    @Column(name = "is_muted")
    private Boolean muted;
    @Column(name = "muted_until")
    private java.time.LocalDateTime mutedUntil;
    @Column(name = "joined_at")
    private java.time.LocalDateTime joinedAt;
}
