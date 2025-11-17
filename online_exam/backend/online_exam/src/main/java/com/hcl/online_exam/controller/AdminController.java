
package com.hcl.online_exam.controller;

import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.service.AdminService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin REST controller.
 * Exposes endpoints for managing users.
 *
 * Provides CRUD operations for user management:
 * - Retrieve all users
 * - Create a new user
 * - Update an existing user
 * - Delete a user by ID
 *
 * @author velmurugan-m
 * @version 1.0
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;

    /**
     * Constructor for AdminController.
     *
     * @param adminService Service layer for admin operations.
     */
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Retrieves all users from the system.
     *
     * @return List of {@link User} objects representing all users.
     */
    @GetMapping("/users")
    public List<User> allUsers() {
        logger.info("API Call: GET /api/admin/users");
        return adminService.getAllUsers();
    }

    /**
     * Creates a new user in the system.
     *
     * @param userReq The {@link User} object containing user details.
     * @return The created {@link User} object.
     */
    @PostMapping("/users")
    public User createUser(@RequestBody User userReq) {
        logger.info("API Call: POST /api/admin/users");
        return adminService.createUser(userReq);
    }

    /**
     * Updates an existing user by ID.
     *
     * @param id   The ID of the user to update.
     * @param body A map containing the fields to update and their new values.
     * @return The updated {@link User} object.
     * @throws IllegalArgumentException if the user ID does not exist or invalid data is provided.
     */
    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody Map<String, String> body) {
        logger.info("API Call: PUT /api/admin/users/{}", id);
        return adminService.updateUser(id, body);
    }

    /**
     * Deletes a user by ID.
     *
     * @param id The ID of the user to delete.
     * @throws IllegalArgumentException if the user ID does not exist.
     */
    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Long id) {
        logger.info("API Call: DELETE /api/admin/users/{}", id);
        adminService.deleteUser(id);
    }
}
