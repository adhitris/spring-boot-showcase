package com.example.demo.config;

import com.example.demo.entity.AuditAction;
import com.example.demo.service.AuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Autowired
    private AuditService auditService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, 
                                      HttpServletResponse response, 
                                      AuthenticationException exception) throws IOException, ServletException {
        
        // Log failed login attempt
        String username = request.getParameter("username");
        if (username != null && !username.trim().isEmpty()) {
            auditService.logUserAction(username, AuditAction.LOGIN_FAILED, 
                    "Failed login attempt: " + exception.getMessage());
        }
        
        // Redirect to login page with error
        response.sendRedirect("/login?error=true");
    }
}
