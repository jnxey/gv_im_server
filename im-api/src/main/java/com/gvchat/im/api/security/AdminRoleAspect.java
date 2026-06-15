package com.gvchat.im.api.security;

import com.gvchat.im.common.enums.UserRole;
import com.gvchat.im.common.exception.ApiException;
import com.gvchat.im.infrastructure.security.SecurityUser;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AdminRoleAspect {

    @Before("@within(com.gvchat.im.api.security.AdminOnly)")
    public void checkAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof SecurityUser user)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        if (user.getRole() != UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin only");
        }
    }
}
