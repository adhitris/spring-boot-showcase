package com.example.demo.config;

import com.example.demo.entity.AuditAction;
import com.example.demo.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    @Autowired
    private AuditService auditService;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Authentication authentication) throws IOException, ServletException {
        
        if (authentication != null) {
            // Log successful logout
            String username = authentication.getName();
            auditService.logUserAction(username, AuditAction.LOGOUT, "User successfully logged out");
        }
        
        // Redirect to login page with logout message
        response.sendRedirect("/login?logout=true");
    }
}
