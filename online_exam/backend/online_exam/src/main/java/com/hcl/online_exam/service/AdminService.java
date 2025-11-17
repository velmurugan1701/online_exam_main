package com.hcl.online_exam.service;
 
import com.hcl.online_exam.entity.User;
import java.util.List;
import java.util.Map;
 
/**
* Service interface for admin operations.
* Defines all user-related actions the Admin can perform.
*/
public interface AdminService {
 
    /**
     * Fetch all users.
     */
    List<User> getAllUsers();
 
    /**
     * Create a new user.
     */
    User createUser(User userReq);
 
    /**
     * Update existing user by ID.
     */
    User updateUser(Long id, Map<String, String> body);
 
    /**
     * Delete user by ID.
     */
    void deleteUser(Long id);
}