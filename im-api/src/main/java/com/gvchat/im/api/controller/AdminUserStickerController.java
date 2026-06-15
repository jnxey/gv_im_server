package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.domain.entity.UserSticker;
import com.gvchat.im.domain.service.UserStickerService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/user-stickers")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminUserStickerController {
private final UserStickerService userStickerService;

    @GetMapping
    public PageResult<UserSticker> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return userStickerService.adminList(page, pageSize);
    }
}
