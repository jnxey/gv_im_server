package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AdminListUsersDto;
import com.gvchat.im.common.dto.AdminUpdateUserStatusDto;
import com.gvchat.im.common.dto.PageResult;
import com.gvchat.im.common.enums.UserStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.User;
import com.gvchat.im.domain.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminUserService {
    private final UserRepository userRepository;

public PageResult<User> listUsers(AdminListUsersDto dto) {
        int page = dto.getPage() != null ? dto.getPage() : 1;
        int pageSize = dto.getPageSize() != null ? dto.getPageSize() : 20;
        Page<User> result = userRepository.findAll(PageRequest.of(page - 1, pageSize));
        return PageResult.<User>builder()
                .items(result.getContent()).total(result.getTotalElements())
                .page(page).pageSize(pageSize).build();
    }

    public User getUserDetail(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public Map<String, Object> updateUserStatus(Long id, AdminUpdateUserStatusDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setStatus(dto.getStatus());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        return Map.of("ok", true);
    }

    public long getUserCount() { return userRepository.count(); }

    public long getTodayNewUsers() {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        return userRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null && !u.getCreatedAt().isBefore(today))
                .count();
    }
}
