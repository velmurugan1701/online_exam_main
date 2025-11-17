package com.hcl.online_exam;

import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.controller.AdminController;
import com.hcl.online_exam.entity.Role;

import com.hcl.online_exam.service.AdminService;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import java.util.Arrays;

import java.util.List;

import java.util.Map;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class AdminControllerTest {

	@Mock

	private AdminService adminService;

	@InjectMocks

	private AdminController adminController;

	private User user;

	private Map<String, String> updateFields;

	@BeforeEach

	void setUp() {

		user = new User();

		user.setId(1L);

		user.setUsername("test_user");

		user.setEmail("test@example.com");

		user.setRole(Role.STUDENT);

		updateFields = new HashMap<>();

		updateFields.put("username", "updated_user");

		updateFields.put("email", "updated@example.com");

		updateFields.put("role", "TEACHER");

	}

	// Test Cases for allUsers

	@Test

	void allUsers_WhenUsersExist_ShouldReturnUserList() {

		// Arrange

		List<User> expectedUsers = Arrays.asList(user);

		when(adminService.getAllUsers()).thenReturn(expectedUsers);

		// Act

		List<User> result = adminController.allUsers();

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(user.getId(), result.get(0).getId());

		verify(adminService, times(1)).getAllUsers();

	}

	@Test

	void allUsers_WhenNoUsersExist_ShouldReturnEmptyList() {

		// Arrange

		when(adminService.getAllUsers()).thenReturn(Arrays.asList());

		// Act

		List<User> result = adminController.allUsers();

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(adminService, times(1)).getAllUsers();

	}

	@Test

	void allUsers_WithMultipleUsers_ShouldReturnAllUsers() {

		// Arrange

		User user2 = new User();

		user2.setId(2L);

		user2.setUsername("user2");

		List<User> expectedUsers = Arrays.asList(user, user2);

		when(adminService.getAllUsers()).thenReturn(expectedUsers);

		// Act

		List<User> result = adminController.allUsers();

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(adminService, times(1)).getAllUsers();

	}

	// Test Cases for createUser

	@Test

	void createUser_WithValidUser_ShouldReturnCreatedUser() {

		// Arrange

		when(adminService.createUser(any(User.class))).thenReturn(user);

		// Act

		User result = adminController.createUser(user);

		// Assert

		assertNotNull(result);

		assertEquals(user.getId(), result.getId());

		assertEquals(user.getUsername(), result.getUsername());

		verify(adminService, times(1)).createUser(user);

	}

	@Test

	void createUser_WithNullUser_ShouldPassNullToService() {

		// Arrange

		when(adminService.createUser(isNull())).thenReturn(null);

		// Act

		User result = adminController.createUser(null);

		// Assert

		assertNull(result);

		verify(adminService, times(1)).createUser(null);

	}

	@Test

	void createUser_WithUserHavingNullFields_ShouldPassToService() {

		// Arrange

		User userWithNullFields = new User();

		userWithNullFields.setUsername(null);

		userWithNullFields.setEmail(null);

		when(adminService.createUser(any(User.class))).thenReturn(userWithNullFields);

		// Act

		User result = adminController.createUser(userWithNullFields);

		// Assert

		assertNotNull(result);

		assertNull(result.getUsername());

		assertNull(result.getEmail());

		verify(adminService, times(1)).createUser(userWithNullFields);

	}

	// Test Cases for updateUser

	@Test

	void updateUser_WithValidIdAndFields_ShouldReturnUpdatedUser() {

		// Arrange

		Long userId = 1L;

		User updatedUser = new User();

		updatedUser.setId(userId);

		updatedUser.setUsername("updated_user");

		when(adminService.updateUser(eq(userId), any(Map.class))).thenReturn(updatedUser);

		// Act

		User result = adminController.updateUser(userId, updateFields);

		// Assert

		assertNotNull(result);

		assertEquals(userId, result.getId());

		assertEquals("updated_user", result.getUsername());

		verify(adminService, times(1)).updateUser(userId, updateFields);

	}

	@Test

	void updateUser_WithPartialUpdateFields_ShouldReturnUpdatedUser() {

		// Arrange

		Long userId = 1L;

		Map<String, String> partialFields = new HashMap<>();

		partialFields.put("username", "partial_update");

		// email and role not provided

		User updatedUser = new User();

		updatedUser.setId(userId);

		updatedUser.setUsername("partial_update");

		when(adminService.updateUser(eq(userId), any(Map.class))).thenReturn(updatedUser);

		// Act

		User result = adminController.updateUser(userId, partialFields);

		// Assert

		assertNotNull(result);

		assertEquals("partial_update", result.getUsername());

		verify(adminService, times(1)).updateUser(userId, partialFields);

	}

	@Test

	void updateUser_WithEmptyUpdateFields_ShouldReturnUser() {

		// Arrange

		Long userId = 1L;

		Map<String, String> emptyFields = new HashMap<>();

		when(adminService.updateUser(eq(userId), any(Map.class))).thenReturn(user);

		// Act

		User result = adminController.updateUser(userId, emptyFields);

		// Assert

		assertNotNull(result);

		verify(adminService, times(1)).updateUser(userId, emptyFields);

	}

	@Test

	void updateUser_WithNullUpdateFields_ShouldPassNullToService() {

		// Arrange

		Long userId = 1L;

		when(adminService.updateUser(eq(userId), isNull())).thenReturn(user);

		// Act

		User result = adminController.updateUser(userId, null);

		// Assert

		assertNotNull(result);

		verify(adminService, times(1)).updateUser(userId, null);

	}

	@Test

	void updateUser_WithNonExistingUserId_ShouldThrowExceptionFromService() {

		// Arrange

		Long nonExistingId = 999L;

		when(adminService.updateUser(eq(nonExistingId), any(Map.class)))

				.thenThrow(new RuntimeException("User not found"));

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			adminController.updateUser(nonExistingId, updateFields);

		});

		verify(adminService, times(1)).updateUser(nonExistingId, updateFields);

	}

	// Test Cases for deleteUser

	@Test

	void deleteUser_WithValidId_ShouldCallService() {

		// Arrange

		Long userId = 1L;

		doNothing().when(adminService).deleteUser(userId);

		// Act

		adminController.deleteUser(userId);

		// Assert

		verify(adminService, times(1)).deleteUser(userId);

	}

	@Test

	void deleteUser_WithNonExistingId_ShouldStillCallService() {

		// Arrange

		Long nonExistingId = 999L;

		doNothing().when(adminService).deleteUser(nonExistingId);

		// Act

		adminController.deleteUser(nonExistingId);

		// Assert

		verify(adminService, times(1)).deleteUser(nonExistingId);

	}

	// Edge Case Tests

	@Test

	void createUser_WithUserHavingSpecialCharacters_ShouldPassToService() {

		// Arrange

		User specialUser = new User();

		specialUser.setUsername("user@123#special");

		specialUser.setEmail("special@example.com");

		when(adminService.createUser(any(User.class))).thenReturn(specialUser);

		// Act

		User result = adminController.createUser(specialUser);

		// Assert

		assertNotNull(result);

		assertEquals("user@123#special", result.getUsername());

		verify(adminService, times(1)).createUser(specialUser);

	}

	@Test

	void updateUser_WithVeryLongFieldValues_ShouldPassToService() {

		// Arrange

		Long userId = 1L;

		Map<String, String> longFields = new HashMap<>();

		String longUsername = "a".repeat(100);

		longFields.put("username", longUsername);

		User updatedUser = new User();

		updatedUser.setUsername(longUsername);

		when(adminService.updateUser(eq(userId), any(Map.class))).thenReturn(updatedUser);

		// Act

		User result = adminController.updateUser(userId, longFields);

		// Assert

		assertNotNull(result);

		assertEquals(longUsername, result.getUsername());

		verify(adminService, times(1)).updateUser(userId, longFields);

	}

	@Test

	void allUsers_WithServiceThrowingException_ShouldPropagateException() {

		// Arrange

		when(adminService.getAllUsers()).thenThrow(new RuntimeException("Database error"));

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			adminController.allUsers();

		});

		verify(adminService, times(1)).getAllUsers();

	}

	@Test

	void createUser_WithServiceThrowingException_ShouldPropagateException() {

		// Arrange

		when(adminService.createUser(any(User.class))).thenThrow(new RuntimeException("Creation failed"));

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			adminController.createUser(user);

		});

		verify(adminService, times(1)).createUser(user);

	}

	@Test

	void updateUser_WithInvalidRoleValue_ShouldPropagateExceptionFromService() {

		// Arrange

		Long userId = 1L;

		Map<String, String> invalidRoleFields = new HashMap<>();

		invalidRoleFields.put("role", "INVALID_ROLE");

		when(adminService.updateUser(eq(userId), any(Map.class)))

				.thenThrow(new IllegalArgumentException("Invalid role value"));

		// Act & Assert

		assertThrows(IllegalArgumentException.class, () -> {

			adminController.updateUser(userId, invalidRoleFields);

		});

		verify(adminService, times(1)).updateUser(userId, invalidRoleFields);

	}

	@Test

	void deleteUser_WithServiceThrowingException_ShouldPropagateException() {

		// Arrange

		Long userId = 1L;

		doThrow(new RuntimeException("Deletion failed")).when(adminService).deleteUser(userId);

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			adminController.deleteUser(userId);

		});

		verify(adminService, times(1)).deleteUser(userId);

	}

}