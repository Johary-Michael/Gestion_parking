package com.example.parking.security;

import com.example.parking.entity.UserRole;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<AppUserDetails> getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails userDetails) {
            return Optional.of(userDetails);
        }
        return Optional.empty();
    }

    public static Optional<Long> getCurrentUserId() {
        return getCurrentUserDetails().map(AppUserDetails::getId);
    }

    public static Optional<String> getCurrentUserEmail() {
        return getCurrentUserDetails().map(AppUserDetails::getEmail);
    }

    public static Optional<UserRole> getCurrentUserRole() {
        return getCurrentUserDetails().map(AppUserDetails::getRole);
    }

    public static boolean hasRole(UserRole role) {
        return getCurrentUserRole().map(r -> r == role).orElse(false);
    }

    public static boolean isAdmin() {
        return hasRole(UserRole.ADMIN);
    }

    public static boolean isManager() {
        return hasRole(UserRole.MANAGER);
    }

    public static boolean isOperator() {
        return hasRole(UserRole.OPERATOR);
    }

    public static boolean isUser() {
        return hasRole(UserRole.USER);
    }
}
