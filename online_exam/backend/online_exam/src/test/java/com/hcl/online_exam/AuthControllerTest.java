package com.hcl.online_exam;

import com.hcl.online_exam.controller.AuthController;
import com.hcl.online_exam.entity.Role;

import com.hcl.online_exam.payload.*;

import com.hcl.online_exam.service.AuthService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpHeaders;

import org.springframework.http.ResponseCookie;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.anyString;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class AuthControllerTest {

	@Mock

	private AuthService authService;

	@Mock

	private Authentication authentication;

	@InjectMocks

	private AuthController authController;

	private LoginRequest loginRequest;

	private SignupRequest signupRequest;

	private AuthenticationResult authResult;

	private UserInfoResponse userInfoResponse;

	@BeforeEach

	void setUp() {

		loginRequest = new LoginRequest();

		loginRequest.setUsername("testuser");

		loginRequest.setPassword("password");

		signupRequest = new SignupRequest();

		signupRequest.setUsername("newuser");

		signupRequest.setEmail("newuser@example.com");

		signupRequest.setPassword("password");

		signupRequest.setRole(Role.STUDENT);

		userInfoResponse = new UserInfoResponse(1L, "testuser", "test@example.com",

				Arrays.asList("ROLE_STUDENT"), "jwt-token");

		ResponseCookie jwtCookie = ResponseCookie.from("jwt", "jwt-token").build();

		authResult = new AuthenticationResult(jwtCookie, userInfoResponse);

	}

	@Test

	void authenticateUser_Successful() {

		// Arrange

		when(authService.login(any(LoginRequest.class))).thenReturn(authResult);

		// Act

		ResponseEntity<?> response = authController.authenticateUser(loginRequest);

		// Assert

		assertNotNull(response);

		assertEquals(200, response.getStatusCodeValue());

		assertTrue(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE));

		assertEquals(userInfoResponse, response.getBody());

		verify(authService).login(any(LoginRequest.class));

	}

//  @Test
//
//  void registerUser_Successful() {
//
//    // Arrange
//
//    ResponseEntity<?> expectedResponse = ResponseEntity.ok(new MessageResponse("User registered successfully!"));
//
//    when(authService.register(any(SignupRequest.class))).thenReturn(expectedResponse);
//
//
//
//    // Act
//
//    ResponseEntity<?> response = authController.registerUser(signupRequest);
//
//
//
//    // Assert
//
//    assertNotNull(response);
//
//    assertEquals(200, response.getStatusCodeValue());
//
//    assertTrue(response.getBody() instanceof MessageResponse);
//
//    assertEquals("User registered successfully!", ((MessageResponse) response.getBody()).getMessage());
//
//    verify(authService).register(any(SignupRequest.class));
//
//  }

//  @Test
//
//  void registerUser_WithAdminRole_Successful() {
//
//    // Arrange
//
//    SignupRequest adminSignup = new SignupRequest();
//
//    adminSignup.setUsername("adminuser");
//
//    adminSignup.setEmail("admin@example.com");
//
//    adminSignup.setPassword("password");
//
//    adminSignup.setRole(Role.ADMIN);
//
//
//
//    ResponseEntity<?> expectedResponse = ResponseEntity.ok(new MessageResponse("User registered successfully!"));
//
//    when(authService.register(any(SignupRequest.class))).thenReturn(expectedResponse);
//
//
//
//    // Act
//
//    ResponseEntity<?> response = authController.registerUser(adminSignup);
//
//
//
//    // Assert
//
//    assertNotNull(response);
//
//    assertEquals(200, response.getStatusCodeValue());
//
//    verify(authService).register(any(SignupRequest.class));
//
//  }

//  @Test
//
//  void currentUserName_WithAuthentication_ReturnsUsername() {
//
//    // Arrange
//
//    when(authentication.getName()).thenReturn("testuser");
//
//
//
//    // Act
//
//    String username = authController.currentUserName(authentication);
//
//
//
//    // Assert
//
//    assertEquals("testuser", username);
//
//    verify(authentication).getName();
//
//  }

	@Test

	void currentUserName_WithoutAuthentication_ReturnsEmptyString() {

		// Act

		String username = authController.currentUserName(null);

		// Assert

		assertEquals("", username);

	}

	@Test

	void getUserDetails_WithAuthentication_ReturnsUserDetails() {

		// Arrange

		when(authService.getCurrentUserDetails(any(Authentication.class))).thenReturn(userInfoResponse);

		// Act

		ResponseEntity<?> response = authController.getUserDetails(authentication);

		// Assert

		assertNotNull(response);

		assertEquals(200, response.getStatusCodeValue());

		assertEquals(userInfoResponse, response.getBody());

		verify(authService).getCurrentUserDetails(authentication);

	}

	@Test

	void signoutUser_ReturnsSuccessMessage() {

		// Arrange

		ResponseCookie cookie = ResponseCookie.from("jwt", "").maxAge(0).build();

		when(authService.logoutUser()).thenReturn(cookie);

		// Act

		ResponseEntity<?> response = authController.signoutUser();

		// Assert

		assertNotNull(response);

		assertEquals(200, response.getStatusCodeValue());

		assertTrue(response.getHeaders().containsKey(HttpHeaders.SET_COOKIE));

		assertTrue(response.getBody() instanceof MessageResponse);

		assertEquals("You've been signed out!", ((MessageResponse) response.getBody()).getMessage());

		verify(authService).logoutUser();

	}

	@Test

	void forgotPassword_ValidEmail_ReturnsSuccess() {

		// Arrange

		MessageResponse expectedResponse = new MessageResponse("OTP generated successfully");

		when(authService.generateOtp(anyString())).thenReturn(expectedResponse);

		// Act

		ResponseEntity<?> response = authController.forgotPassword("test@example.com");

		// Assert

		assertNotNull(response);

		assertEquals(200, response.getStatusCodeValue());

		assertEquals(expectedResponse, response.getBody());

		verify(authService).generateOtp("test@example.com");

	}

	@Test

	void verifyOtp_ValidOtp_ReturnsSuccess() {

		// Arrange

		when(authService.verifyOtp(anyString(), anyInt())).thenReturn(true);

		// Act

		ResponseEntity<?> response = authController.verifyOtp("test@example.com", 1234);

		// Assert

		assertNotNull(response);

		assertEquals(200, response.getStatusCodeValue());

		assertTrue(response.getBody() instanceof MessageResponse);

		assertEquals("OTP verified successfully", ((MessageResponse) response.getBody()).getMessage());

	}

	@Test

	void verifyOtp_InvalidOtp_ReturnsBadRequest() {

		// Arrange

		when(authService.verifyOtp(anyString(), anyInt())).thenReturn(false);

		// Act

		ResponseEntity<?> response = authController.verifyOtp("test@example.com", 9999);

		// Assert

		assertNotNull(response);

		assertEquals(400, response.getStatusCodeValue());

		assertTrue(response.getBody() instanceof MessageResponse);

		assertEquals("Invalid or expired OTP", ((MessageResponse) response.getBody()).getMessage());

	}

	@Test

	void resetPassword_Successful_ReturnsSuccess() {

		// Arrange

		when(authService.resetPassword(anyString(), anyString())).thenReturn(true);

		// Act

		ResponseEntity<?> response = authController.resetPassword("test@example.com", "newPassword");

		// Assert

		assertNotNull(response);

		assertEquals(200, response.getStatusCodeValue());

		assertTrue(response.getBody() instanceof MessageResponse);

		assertEquals("Password reset successful", ((MessageResponse) response.getBody()).getMessage());

	}

	@Test

	void resetPassword_Failed_ReturnsBadRequest() {

		// Arrange

		when(authService.resetPassword(anyString(), anyString())).thenReturn(false);

		// Act

		ResponseEntity<?> response = authController.resetPassword("test@example.com", "newPassword");

		// Assert

		assertNotNull(response);

		assertEquals(400, response.getStatusCodeValue());

		assertTrue(response.getBody() instanceof MessageResponse);

		assertEquals("Failed to reset password", ((MessageResponse) response.getBody()).getMessage());

	}

	@Test

	void toStringMethods_WorkCorrectly() {

		// Test LoginRequest toString

		LoginRequest login = new LoginRequest();

		login.setUsername("user");

		login.setPassword("pass");

		assertTrue(login.toString().contains("user"));

		// Test MessageResponse toString

		MessageResponse msg = new MessageResponse("test");

		assertTrue(msg.toString().contains("test"));

		// Test SignupRequest toString

		SignupRequest signup = new SignupRequest();

		signup.setUsername("user");

		signup.setEmail("email@test.com");

		signup.setPassword("pass");

		signup.setRole(Role.STUDENT);

		assertTrue(signup.toString().contains("user"));

	}

}