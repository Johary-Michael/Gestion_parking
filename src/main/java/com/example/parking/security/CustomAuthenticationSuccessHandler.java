package com.example.parking.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        boolean isUser = false;
        boolean isOperator = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_USER".equals(role)) {
                isUser = true;
            } else if ("ROLE_OPERATOR".equals(role)) {
                isOperator = true;
            }
        }

        if (isUser) {
            response.sendRedirect(request.getContextPath() + "/reservations");
        } else if (isOperator) {
            response.sendRedirect(request.getContextPath() + "/records");
        } else {
            // ADMIN or MANAGER
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }
}
