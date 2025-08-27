package com.example.demo.service;

import com.example.demo.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    @Lazy
    private UserService userService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        
        String email = oAuth2User.getAttribute("email");
        
        // Find or create user
        Optional<User> optionalUser = userService.getUserByEmail(email);
        String role = "ROLE_USER"; // Default role
        
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            role = "ROLE_" + user.getRole();
        }
        
        return new DefaultOAuth2User(
            Collections.singletonList(new SimpleGrantedAuthority(role)),
            oAuth2User.getAttributes(),
            "email"
        );
    }
}
