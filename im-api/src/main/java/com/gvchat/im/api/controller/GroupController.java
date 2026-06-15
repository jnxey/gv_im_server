package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AddMembersDto;
import com.gvchat.im.common.dto.CreateGroupDto;
import com.gvchat.im.common.dto.MuteMemberDto;
import com.gvchat.im.common.dto.SetRoleDto;
import com.gvchat.im.common.dto.UpdateGroupDto;
import com.gvchat.im.domain.entity.Group;
import com.gvchat.im.domain.entity.GroupMember;
import com.gvchat.im.domain.service.GroupService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class GroupController {
private final GroupService groupService;

    @PostMapping
    public Group createGroup(@CurrentUser SecurityUser user, @Valid @RequestBody CreateGroupDto dto) {
        return groupService.createGroup(user.getId(), dto);
    }

    @GetMapping("/mine")
    public List<Group> getMyGroups(@CurrentUser SecurityUser user) {
        return groupService.getUserGroups(user.getId());
    }

    @GetMapping("/{id}")
    public Group getGroupInfo(@PathVariable Long id) {
        return groupService.getGroupInfo(id);
    }

    @GetMapping("/{id}/members")
    public List<GroupMember> getMembers(@PathVariable Long id) {
        return groupService.getGroupMembers(id);
    }

    @PutMapping("/{id}")
    public Group updateGroup(@CurrentUser SecurityUser user, @PathVariable Long id, @Valid @RequestBody UpdateGroupDto dto) {
        return groupService.updateGroup(id, user.getId(), dto);
    }

    @PostMapping("/{id}/members")
    public Map<String, Integer> addMembers(@CurrentUser SecurityUser user, @PathVariable Long id, @Valid @RequestBody AddMembersDto dto) {
        return groupService.addMembers(id, user.getId(), dto);
    }

    @DeleteMapping("/{id}/members/{userId}")
    public void removeMember(@CurrentUser SecurityUser user, @PathVariable Long id, @PathVariable Long userId) {
        groupService.removeMember(id, user.getId(), userId);
    }

    @PostMapping("/{id}/leave")
    public void leaveGroup(@CurrentUser SecurityUser user, @PathVariable Long id) {
        groupService.leaveGroup(id, user.getId());
    }

    @PostMapping("/{id}/mute")
    public GroupMember muteMember(@CurrentUser SecurityUser user, @PathVariable Long id, @Valid @RequestBody MuteMemberDto dto) {
        return groupService.muteMember(id, user.getId(), dto);
    }

    @PostMapping("/{id}/role")
    public GroupMember setRole(@CurrentUser SecurityUser user, @PathVariable Long id, @Valid @RequestBody SetRoleDto dto) {
        return groupService.setRole(id, user.getId(), dto);
    }

    @DeleteMapping("/{id}")
    public void dissolveGroup(@CurrentUser SecurityUser user, @PathVariable Long id) {
        groupService.dissolveGroup(id, user.getId());
    }
}
