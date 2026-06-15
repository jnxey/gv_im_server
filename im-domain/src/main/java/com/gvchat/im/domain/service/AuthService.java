package com.gvchat.im.domain.service;

import com.gvchat.im.common.dto.AuthUserDto;
import com.gvchat.im.common.dto.LoginDto;
import com.gvchat.im.common.dto.RegisterDto;
import com.gvchat.im.common.dto.TokenResponseDto;
import com.gvchat.im.common.enums.UserStatus;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.domain.entity.PointAccount;
import com.gvchat.im.domain.entity.User;
import com.gvchat.im.domain.port.TokenProvider;
import com.gvchat.im.domain.repository.PointAccountRepository;
import com.gvchat.im.domain.repository.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final PointAccountRepository pointAccountRepository;
    private final TokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

public TokenResponseDto register(RegisterDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }
        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .nickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .signature("")
                .status(UserStatus.ACTIVE)
                .role(com.gvchat.im.common.enums.UserRole.USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        User saved = userRepository.save(user);
        createPointAccountForNewUser(saved.getId());
        return buildTokenResponse(saved);
    }

    public TokenResponseDto login(LoginDto dto) {
        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Account inactive");
        }
        return buildTokenResponse(user);
    }

    private void createPointAccountForNewUser(Long userId) {
        try {
            PointAccount account = PointAccount.builder()
                    .userId(userId)
                    .balance(0)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            pointAccountRepository.save(account);
        } catch (DataIntegrityViolationException ignored) {
            // concurrent insert — idempotent
        } catch (Exception ignored) {
            // table not ready — lazy create on first points access
        }
    }

    private TokenResponseDto buildTokenResponse(User user) {
        String token = tokenProvider.createAccessToken(user.getId(), user.getUsername());
        AuthUserDto authUser = AuthUserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
        return TokenResponseDto.builder().accessToken(token).user(authUser).build();
    }
}
