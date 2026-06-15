package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.ChangePasswordDto;
import com.gvchat.im.common.dto.DeleteAccountDto;
import com.gvchat.im.common.dto.SearchUserDto;
import com.gvchat.im.common.dto.UpdateUserDto;
import com.gvchat.im.domain.entity.User;
import com.gvchat.im.domain.service.UserService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
private final UserService userService;

    @GetMapping("/me")
    public User getMe(@CurrentUser SecurityUser user) {
        return userService.findById(user.getId());
    }

    @GetMapping("/search")
    public List<User> search(@ModelAttribute SearchUserDto dto) {
        return userService.searchUsers(dto.getKeyword());
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PutMapping("/me")
    public User updateMe(@CurrentUser SecurityUser user, @Valid @RequestBody UpdateUserDto dto) {
        return userService.updateProfile(user.getId(), dto);
    }

    @PutMapping("/me/password")
    public Map<String, Boolean> changePassword(@CurrentUser SecurityUser user, @Valid @RequestBody ChangePasswordDto dto) {
        userService.changePassword(user.getId(), dto.getCurrentPassword(), dto.getNewPassword());
        return Map.of("ok", true);
    }

    @DeleteMapping("/me")
    public Map<String, Boolean> deleteMe(@CurrentUser SecurityUser user, @Valid @RequestBody DeleteAccountDto dto) {
        userService.deleteAccount(user.getId(), dto.getPassword());
        return Map.of("ok", true);
    }
}
