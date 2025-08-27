package com.example.demo.service;

import com.example.demo.entity.AuditAction;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuditService auditService;

    // Create a new user
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }
        
        // Encode password before saving (only if password is provided)
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            throw new RuntimeException("Password is required for new users");
        }
        
        // Set default role if not specified
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        
        User savedUser = userRepository.save(user);
        
        // Log user creation
        auditService.logAction("User", savedUser.getId(), AuditAction.CREATE, 
                "User account created: " + savedUser.getEmail());
        
        return savedUser;
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get user by ID
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // Get user by email
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // Search users by name
    public List<User> searchUsersByName(String name) {
        return userRepository.findByNameContainingIgnoreCase(name);
    }

    // Update user
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Store original values for audit
        User originalUser = new User();
        originalUser.setId(user.getId());
        originalUser.setName(user.getName());
        originalUser.setEmail(user.getEmail());
        originalUser.setPhone(user.getPhone());
        originalUser.setRole(user.getRole());

        // Check if email is being changed to an existing email
        if (!user.getEmail().equals(userDetails.getEmail()) && 
            userRepository.existsByEmail(userDetails.getEmail())) {
            throw new RuntimeException("Email already exists: " + userDetails.getEmail());
        }

        user.setName(userDetails.getName());
        user.setEmail(userDetails.getEmail());
        user.setPhone(userDetails.getPhone());
        
        // Only update password if it's provided and not empty
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
            auditService.logAction("User", user.getId(), AuditAction.PASSWORD_CHANGE, 
                    "Password changed for user: " + user.getEmail());
        }
        
        // Update role if provided and changed
        if (userDetails.getRole() != null && !userDetails.getRole().isEmpty() && 
            !userDetails.getRole().equals(originalUser.getRole())) {
            user.setRole(userDetails.getRole());
            auditService.logAction("User", user.getId(), AuditAction.ROLE_CHANGE, 
                    "Role changed from " + originalUser.getRole() + " to " + userDetails.getRole() + 
                    " for user: " + user.getEmail());
        }

        User savedUser = userRepository.save(user);
        
        // Log user update
        auditService.logAction("User", savedUser.getId(), AuditAction.UPDATE, 
                "User account updated: " + savedUser.getEmail());

        return savedUser;
    }

    // Delete user
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        
        // Log user deletion before deleting
        auditService.logAction("User", user.getId(), AuditAction.DELETE, 
                "User account deleted: " + user.getEmail());
        
        userRepository.delete(user);
    }

    // Check if user exists
    public boolean userExists(Long id) {
        return userRepository.existsById(id);
    }
}
