package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.HandleFriendRequestDto;
import com.gvchat.im.common.dto.SendFriendRequestDto;
import com.gvchat.im.common.dto.UpdateFriendDto;
import com.gvchat.im.domain.entity.Friend;
import com.gvchat.im.domain.entity.FriendRequest;
import com.gvchat.im.domain.service.FriendService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/friends")
@RequiredArgsConstructor
public class FriendController {
private final FriendService friendService;

    @PostMapping("/request")
    public FriendRequest sendRequest(@CurrentUser SecurityUser user, @Valid @RequestBody SendFriendRequestDto dto) {
        return friendService.sendRequest(user.getId(), dto);
    }

    @PutMapping("/request/{id}")
    public FriendRequest handleRequest(@CurrentUser SecurityUser user, @PathVariable Long id,
                                       @Valid @RequestBody HandleFriendRequestDto dto) {
        return friendService.handleRequest(user.getId(), id, dto);
    }

    @GetMapping("/requests/pending")
    public List<FriendRequest> getPendingRequests(@CurrentUser SecurityUser user) {
        return friendService.getPendingRequests(user.getId());
    }

    @GetMapping
    public List<Friend> getFriendList(@CurrentUser SecurityUser user) {
        return friendService.getFriendList(user.getId());
    }

    @GetMapping("/groups")
    public List<String> getFriendGroups(@CurrentUser SecurityUser user) {
        return friendService.getFriendGroups(user.getId());
    }

    @GetMapping("/blocked")
    public List<Friend> getBlockedList(@CurrentUser SecurityUser user) {
        return friendService.getBlockedList(user.getId());
    }

    @PutMapping("/{friendId}")
    public Friend updateFriend(@CurrentUser SecurityUser user, @PathVariable Long friendId,
                               @Valid @RequestBody UpdateFriendDto dto) {
        return friendService.updateFriend(user.getId(), friendId, dto);
    }

    @PostMapping("/{friendId}/block")
    public Friend blockFriend(@CurrentUser SecurityUser user, @PathVariable Long friendId) {
        return friendService.blockFriend(user.getId(), friendId);
    }

    @PostMapping("/{friendId}/unblock")
    public Friend unblockFriend(@CurrentUser SecurityUser user, @PathVariable Long friendId) {
        return friendService.unblockFriend(user.getId(), friendId);
    }

    @DeleteMapping("/{friendId}")
    public void deleteFriend(@CurrentUser SecurityUser user, @PathVariable Long friendId) {
        friendService.deleteFriend(user.getId(), friendId);
    }
}
