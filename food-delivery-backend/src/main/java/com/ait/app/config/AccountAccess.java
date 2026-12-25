package com.ait.app.config;

import com.ait.app.entity.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

public final class AccountAccess {
    private AccountAccess() {}
    public static boolean canAccess(User user) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && (authentication.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())) || user.getEmail().equals(authentication.getName()));
    }
    public static void require(User user) {
        if (!canAccess(user)) throw new AccessDeniedException("This record belongs to another account");
    }
}
