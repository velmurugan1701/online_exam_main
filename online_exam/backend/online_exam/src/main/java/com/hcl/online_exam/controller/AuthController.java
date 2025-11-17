package com.hcl.online_exam.controller;

import com.hcl.online_exam.payload.LoginRequest;

import com.hcl.online_exam.payload.MessageResponse;
import com.hcl.online_exam.payload.SignupRequest;
import com.hcl.online_exam.payload.UserInfoResponse;
import com.hcl.online_exam.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ✅ LOGIN → Generates JWT, stores in HttpOnly cookie
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        System.out.println("Login Request Received ---> " + loginRequest);
        var result = authService.login(loginRequest);

        // result contains: ResponseCookie + UserInfoResponse
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.getJwtCookie().toString())
                .body(result.getResponse());
    }

    // ✅ SIGNUP → Registers new user
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        System.out.println("Signup Request ---> " + signUpRequest);
        return authService.register(signUpRequest);
    }

    // ✅ CURRENT USERNAME
    @GetMapping("/username")
    public String currentUserName(Authentication authentication) {
        if (authentication != null) {
            System.out.println("Authenticated username ---> " + authentication.getName());
            return authentication.getName();
        } else {
            return "";
        }
    }

    // ✅ CURRENT USER DETAILS (with roles, email, etc.)
    @GetMapping("/user")
    public ResponseEntity<?> getUserDetails(Authentication authentication) {
        System.out.println("Authenticated user details ---> " + authentication);
        return ResponseEntity.ok(authService.getCurrentUserDetails(authentication));
    }

    // ✅ LOGOUT → Clears the JWT cookie
    @PostMapping("/signout")
    public ResponseEntity<?> signoutUser() {
        ResponseCookie cookie = authService.logoutUser();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new MessageResponse("You've been signed out!"));
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        return ResponseEntity.ok(authService.generateOtp(email));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestParam String email, @RequestParam int otp) {
        boolean isValid = authService.verifyOtp(email, otp);
        if (isValid) {
            return ResponseEntity.ok(new MessageResponse("OTP verified successfully"));
        } else {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid or expired OTP"));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestParam String email, @RequestParam String newPassword) {
        boolean isReset = authService.resetPassword(email, newPassword);
        if (isReset) {
            return ResponseEntity.ok(new MessageResponse("Password reset successful"));
        } else {
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to reset password"));
        }
    }
}
