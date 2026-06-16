package com.hazchem.supervision.util;

import cn.hutool.core.util.StrUtil;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.hazchem.supervision.security.LoginUser;

public class SecurityUtils {

    public static Long getCurrentUserId() {
        LoginUser loginUser = getCurrentUser();
        return loginUser != null ? loginUser.getUserId() : null;
    }

    public static String getCurrentUsername() {
        LoginUser loginUser = getCurrentUser();
        return loginUser != null ? loginUser.getUsername() : null;
    }

    public static LoginUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            return (LoginUser) authentication.getPrincipal();
        }
        return null;
    }

    public static boolean isAdmin() {
        LoginUser loginUser = getCurrentUser();
        return loginUser != null && loginUser.getRoles() != null && loginUser.getRoles().contains("admin");
    }

    public static boolean hasRole(String role) {
        LoginUser loginUser = getCurrentUser();
        return loginUser != null && loginUser.getRoles() != null && loginUser.getRoles().contains(role);
    }
}
