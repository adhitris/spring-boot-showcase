package com.example.demo.config;

import com.example.demo.entity.AuditAction;
import com.example.demo.entity.User;
import com.example.demo.service.AuditService;
import com.example.demo.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    @Lazy
    private UserService userService;

    @Autowired
    @Lazy
    private AuditService auditService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
        
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture");
        
        // Check if user exists, if not create a new one
        Optional<User> optionalUser = userService.getUserByEmail(email);
        User user;
        if (optionalUser.isEmpty()) {
            user = new User();
            user.setEmail(email);
            user.setName(name != null ? name : email);
            user.setRole("USER"); // Default role for OAuth2 users
            user.setEnabled(true);
            user.setProvider("GOOGLE");
            user.setProviderId(oAuth2User.getAttribute("sub"));
            if (picture != null) {
                user.setProfilePicture(picture);
            }
            
            User savedUser = userService.createUser(user);
            
            // Log user registration
            auditService.logAction("User", savedUser.getId(), AuditAction.CREATE, 
                                  "New user registered via Google OAuth2: " + email);
            user = savedUser;
        } else {
            user = optionalUser.get();
            // Update user info from Google if needed
            boolean updated = false;
            User userToUpdate = new User();
            userToUpdate.setId(user.getId());
            userToUpdate.setEmail(user.getEmail());
            userToUpdate.setName(name != null ? name : user.getName());
            userToUpdate.setPhone(user.getPhone());
            userToUpdate.setRole(user.getRole());
            userToUpdate.setEnabled(user.isEnabled());
            userToUpdate.setProvider(user.getProvider());
            userToUpdate.setProviderId(user.getProviderId());
            userToUpdate.setProfilePicture(picture != null ? picture : user.getProfilePicture());
            
            if ((name != null && !name.equals(user.getName())) ||
                (picture != null && !picture.equals(user.getProfilePicture()))) {
                User savedUser = userService.updateUser(user.getId(), userToUpdate);
                auditService.logAction("User", savedUser.getId(), AuditAction.UPDATE, 
                                      "User profile updated from Google OAuth2");
                user = savedUser;
            }
        }

        // Log successful OAuth2 login
        auditService.logAction("Authentication", null, AuditAction.LOGIN_SUCCESS, 
                              "User successfully logged in via Google OAuth2: " + email);

        // Redirect based on user role
        if ("ADMIN".equals(user.getRole())) {
            response.sendRedirect("/audit");
        } else {
            response.sendRedirect("/web/dashboard");
        }
    }
}
