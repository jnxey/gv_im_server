package com.gvchat.im.api.controller;

import com.gvchat.im.api.security.CurrentUser;
import com.gvchat.im.common.dto.AdminListUsersDto;
import com.gvchat.im.common.dto.AdminUpdateUserStatusDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.domain.entity.User;
import com.gvchat.im.domain.service.AdminUserService;
import com.gvchat.im.infrastructure.security.SecurityUser;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/users")
@com.gvchat.im.api.security.AdminOnly
@RequiredArgsConstructor
public class AdminUserController {
private final AdminUserService adminUserService;

    @GetMapping
    public PageResult<User> list(@ModelAttribute AdminListUsersDto dto) {
        return adminUserService.listUsers(dto);
    }

    @GetMapping("/{id}")
    public User detail(@PathVariable Long id) {
        return adminUserService.getUserDetail(id);
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @Valid @RequestBody AdminUpdateUserStatusDto dto) {
        return adminUserService.updateUserStatus(id, dto);
    }
}
