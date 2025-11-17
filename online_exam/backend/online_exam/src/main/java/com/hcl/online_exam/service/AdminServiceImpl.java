package com.hcl.online_exam.service;

import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.repository.UserRepository;
import com.hcl.online_exam.service.AdminService;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
 
import java.util.List;
import java.util.Map;
 
/**
* Implementation of AdminService.
* Contains the business logic for user management.
*/
@Service
public class AdminServiceImpl implements AdminService {
 
    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);
 
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
 
    public AdminServiceImpl(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }
 
    /**
     * Returns a list of all users.
     */
    @Override
    public List<User> getAllUsers() {
        logger.info("Fetching all users");
        return userRepo.findAll();
    }
 
    /**
     * Creates a new user with encoded password.
     */
    @Override
    public User createUser(User userReq) {
 
        logger.info("Creating new user: {}", userReq.getUsername());
 
        User user = new User();
        user.setUsername(userReq.getUsername());
        user.setEmail(userReq.getEmail());
        user.setPassword(passwordEncoder.encode(userReq.getPassword())); // encode password
        user.setRole(userReq.getRole()); // store role
 
        return userRepo.save(user);
    }
 
    /**
     * Updates a user's username, email, and role.
     */
    @Override
    public User updateUser(Long id, Map<String, String> body) {
 
        logger.info("Updating user with ID: {}", id);
 
        // Fetch user or throw exception (handled by GlobalExceptionHandler)
        User u = userRepo.findById(id).orElseThrow();
 
        // Update username
        u.setUsername(body.getOrDefault("username", u.getUsername()));
 
        // Update email
        u.setEmail(body.getOrDefault("email", u.getEmail()));
 
        // Update role if provided
        if (body.containsKey("role")) {
            u.setRole(Role.valueOf(body.get("role")));
        }
 
        return userRepo.save(u);
    }
 
    /**
     * Deletes user by ID.
     */
    @Override
    public void deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);
        userRepo.deleteById(id);
    }
}