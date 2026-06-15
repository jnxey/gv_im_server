package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AddUserStickerDto;
import com.gvchat.im.common.dto.BatchAddUserStickerDto;
import com.gvchat.im.domain.entity.UserSticker;
import com.gvchat.im.domain.service.UserStickerService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user-stickers")
@RequiredArgsConstructor
public class UserStickerController {
private final UserStickerService userStickerService;

    @GetMapping
    public List<UserSticker> list(@CurrentUser SecurityUser user) {
        return userStickerService.listByUser(user.getId());
    }

    @PostMapping
    public UserSticker add(@CurrentUser SecurityUser user, @Valid @RequestBody AddUserStickerDto dto) {
        return userStickerService.add(user.getId(), dto);
    }

    @PostMapping("/batch")
    public List<UserSticker> batchAdd(@CurrentUser SecurityUser user, @Valid @RequestBody BatchAddUserStickerDto dto) {
        return userStickerService.batchAdd(user.getId(), dto);
    }

    @DeleteMapping("/{id}")
    public void remove(@CurrentUser SecurityUser user, @PathVariable Integer id) {
        userStickerService.remove(user.getId(), id);
    }
}
