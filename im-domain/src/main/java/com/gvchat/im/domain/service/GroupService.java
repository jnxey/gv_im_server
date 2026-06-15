package com.gvchat.im.domain.service;

import com.gvchat.im.common.constant.WsEvents;
import com.gvchat.im.common.dto.AddMembersDto;
import com.gvchat.im.common.dto.CreateGroupDto;
import com.gvchat.im.common.dto.MuteMemberDto;
import com.gvchat.im.common.dto.SetRoleDto;
import com.gvchat.im.common.dto.UpdateGroupDto;
import com.gvchat.im.common.enums.GroupRole;
import com.gvchat.im.common.enums.GroupStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.common.port.ImNotificationPort;
import com.gvchat.im.domain.entity.Group;
import com.gvchat.im.domain.entity.GroupMember;
import com.gvchat.im.domain.repository.GroupMemberRepository;
import com.gvchat.im.domain.repository.GroupRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.gvchat.im.common.port.ImNotificationPort notificationPort;

private static final Map<GroupRole, Integer> ROLE_RANK = Map.of(
            GroupRole.OWNER, 3, GroupRole.ADMIN, 2, GroupRole.MEMBER, 1);

    public Group createGroup(Long ownerId, CreateGroupDto dto) {
        Group group = Group.builder()
                .name(dto.getName())
                .avatar(dto.getAvatar())
                .ownerId(ownerId)
                .announcement("")
                .maxMembers(500)
                .status(GroupStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        Group saved = groupRepository.save(group);
        persistOwnerMember(saved.getId(), ownerId);
        if (dto.getMemberIds() != null) {
            List<Long> invitees = dto.getMemberIds().stream().filter(id -> !id.equals(ownerId)).distinct().toList();
            addMemberRows(saved.getId(), invitees, GroupRole.MEMBER);
        }
        notifyGroupSync(saved.getId());
        return saved;
    }

    public Map<String, Integer> addMembers(Long groupId, Long operatorId, AddMembersDto dto) {
        getMemberOrThrow(groupId, operatorId);
        Group group = getGroupOrThrow(groupId);
        Set<Long> existing = groupMemberRepository.findByGroupIdOrderByJoinedAtAsc(groupId).stream()
                .map(GroupMember::getUserId).collect(Collectors.toSet());
        List<Long> newIds = dto.getUserIds().stream().filter(id -> !existing.contains(id)).toList();
        long capacity = group.getMaxMembers() != null ? group.getMaxMembers() : 500;
        if (existing.size() + newIds.size() > capacity) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Group capacity exceeded");
        }
        addMemberRows(groupId, newIds, GroupRole.MEMBER);
        notifyGroupSync(groupId);
        return Map.of("added", newIds.size());
    }

    public void removeMember(Long groupId, Long operatorId, Long targetUserId) {
        if (operatorId.equals(targetUserId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Use leave instead");
        }
        GroupMember operator = getMemberOrThrow(groupId, operatorId);
        GroupMember target = getMemberOrThrow(groupId, targetUserId);
        if (ROLE_RANK.get(operator.getRole()) <= ROLE_RANK.get(target.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Cannot remove member");
        }
        groupMemberRepository.delete(target);
    }

    public void leaveGroup(Long groupId, Long userId) {
        GroupMember member = getMemberOrThrow(groupId, userId);
        if (member.getRole() == GroupRole.OWNER) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Owner must transfer first");
        }
        groupMemberRepository.delete(member);
    }

    public Group updateGroup(Long groupId, Long operatorId, UpdateGroupDto dto) {
        getMemberOrThrow(groupId, operatorId);
        Group group = getGroupOrThrow(groupId);
        if (dto.getName() != null) group.setName(dto.getName());
        if (dto.getAvatar() != null) group.setAvatar(dto.getAvatar());
        if (dto.getAnnouncement() != null) group.setAnnouncement(dto.getAnnouncement());
        group.setUpdatedAt(LocalDateTime.now());
        return groupRepository.save(group);
    }

    public GroupMember muteMember(Long groupId, Long operatorId, MuteMemberDto dto) {
        GroupMember operator = getMemberOrThrow(groupId, operatorId);
        if (operator.getRole() == GroupRole.MEMBER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admin can mute");
        }
        GroupMember target = getMemberOrThrow(groupId, dto.getUserId());
        if (dto.getDuration() != null && dto.getDuration() > 0) {
            target.setMuted(true);
            target.setMutedUntil(LocalDateTime.now().plusMinutes(dto.getDuration()));
        } else {
            target.setMuted(false);
            target.setMutedUntil(null);
        }
        return groupMemberRepository.save(target);
    }

    public GroupMember setRole(Long groupId, Long operatorId, SetRoleDto dto) {
        GroupMember operator = getMemberOrThrow(groupId, operatorId);
        if (operator.getRole() != GroupRole.OWNER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only owner can set role");
        }
        GroupMember target = getMemberOrThrow(groupId, dto.getUserId());
        target.setRole(GroupRole.fromValue(dto.getRole()));
        return groupMemberRepository.save(target);
    }

    public void dissolveGroup(Long groupId, Long operatorId) {
        Group group = getGroupOrThrow(groupId);
        if (!group.getOwnerId().equals(operatorId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only owner can dissolve");
        }
        group.setStatus(GroupStatus.DISSOLVED);
        group.setUpdatedAt(LocalDateTime.now());
        groupRepository.save(group);
    }

    public Group getGroupInfo(Long groupId) {
        return getGroupOrThrow(groupId);
    }

    public List<GroupMember> getGroupMembers(Long groupId) {
        return groupMemberRepository.findByGroupIdOrderByJoinedAtAsc(groupId);
    }

    public List<Group> getUserGroups(Long userId) {
        return groupMemberRepository.findByUserId(userId).stream()
                .map(m -> groupRepository.findById(m.getGroupId()).orElse(null))
                .filter(g -> g != null && g.getStatus() == GroupStatus.ACTIVE)
                .toList();
    }

    public boolean isMember(Long groupId, Long userId) {
        return groupMemberRepository.findByGroupIdAndUserId(groupId, userId).isPresent();
    }

    public boolean isMuted(Long groupId, Long userId) {
        return groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .map(m -> Boolean.TRUE.equals(m.getMuted()) && (m.getMutedUntil() == null || m.getMutedUntil().isAfter(LocalDateTime.now())))
                .orElse(false);
    }

    private Group getGroupOrThrow(Long groupId) {
        return groupRepository.findById(groupId)
                .filter(g -> g.getStatus() == GroupStatus.ACTIVE)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Group not found"));
    }

    private GroupMember getMemberOrThrow(Long groupId, Long userId) {
        return groupMemberRepository.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Not a group member"));
    }

    private void persistOwnerMember(Long groupId, Long ownerId) {
        groupMemberRepository.save(GroupMember.builder()
                .groupId(groupId).userId(ownerId).role(GroupRole.OWNER).nickname("")
                .muted(false).joinedAt(LocalDateTime.now()).build());
    }

    private void addMemberRows(Long groupId, List<Long> userIds, GroupRole role) {
        LocalDateTime now = LocalDateTime.now();
        for (Long uid : userIds) {
            groupMemberRepository.save(GroupMember.builder()
                    .groupId(groupId).userId(uid).role(role).nickname("")
                    .muted(false).joinedAt(now).build());
        }
    }

    private void notifyGroupSync(Long groupId) {
        if (notificationPort == null) return;
        Map<String, Object> data = new HashMap<>();
        data.put("group_id", groupId);
        notificationPort.sendToGroup(groupId, WsEvents.GROUP_NOTIFY, data);
    }
}
