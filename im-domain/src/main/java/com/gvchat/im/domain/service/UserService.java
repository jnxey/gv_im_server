package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.ChangePasswordDto;
import com.gvchat.im.common.dto.UpdateUserDto;
import com.gvchat.im.common.enums.UserStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.User;
import com.gvchat.im.domain.repository.UserRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public User updateProfile(Long userId, UpdateUserDto dto) {
        User user = findById(userId);
        if (dto.getNickname() != null) user.setNickname(dto.getNickname());
        if (dto.getAvatar() != null) user.setAvatar(dto.getAvatar());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getSignature() != null) user.setSignature(dto.getSignature());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Password incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public List<User> searchUsers(String keyword) {
        String kw = keyword == null ? "" : keyword.trim();
        if (kw.isEmpty()) return List.of();
        String pattern = "%" + kw.replace("%", "\\%").replace("_", "\\_") + "%";
        return userRepository.findAll().stream()
                .filter(u -> u.getUsername().contains(kw) || (u.getNickname() != null && u.getNickname().contains(kw))
                        || (u.getPhone() != null && u.getPhone().equals(kw)))
                .limit(20)
                .toList();
    }

    public void deleteAccount(Long userId, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.GONE, "Account already cancelled");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Password incorrect");
        }
        byte[] rnd = new byte[32];
        new SecureRandom().nextBytes(rnd);
        String deadPassword = passwordEncoder.encode(java.util.HexFormat.of().formatHex(rnd));
        String newUsername = ("deleted_" + userId + "_" + System.currentTimeMillis());
        if (newUsername.length() > 64) newUsername = newUsername.substring(0, 64);
        user.setStatus(UserStatus.DISABLED);
        user.setUsername(newUsername);
        user.setPassword(deadPassword);
        user.setNickname("已注销用户");
        user.setAvatar("");
        user.setEmail("");
        user.setPhone("");
        user.setSignature("");
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }
}
