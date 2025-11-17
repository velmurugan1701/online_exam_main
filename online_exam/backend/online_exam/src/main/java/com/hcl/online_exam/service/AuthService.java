package com.hcl.online_exam.service;

import com.hcl.online_exam.payload.*;

import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

public interface AuthService {

    AuthenticationResult login(LoginRequest loginRequest);

    ResponseEntity<?> register(SignupRequest signupRequest);

    ResponseCookie logoutUser();

    UserInfoResponse getCurrentUserDetails(Authentication authentication);
    
    MessageResponse generateOtp(String email);
    
    boolean verifyOtp(String email, int otp);
    
    boolean resetPassword(String email, String newPassword);
}
