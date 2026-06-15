package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AdminListFriendsDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.domain.entity.Friend;
import com.gvchat.im.domain.service.AdminFriendService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/friends")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminFriendController {
private final AdminFriendService adminFriendService;

    @GetMapping
    public PageResult<Friend> list(@ModelAttribute AdminListFriendsDto dto) {
        return adminFriendService.listFriends(dto);
    }
}
