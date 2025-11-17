package com.hcl.online_exam;

import com.hcl.online_exam.entity.User;

import com.hcl.online_exam.entity.Role;

import com.hcl.online_exam.repository.UserRepository;
import com.hcl.online_exam.service.AdminServiceImpl;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

import java.util.List;

import java.util.Map;

import java.util.Optional;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class AdminServiceImplTest {

	@Mock

	private UserRepository userRepo;

	@Mock

	private PasswordEncoder passwordEncoder;

	@InjectMocks

	private AdminServiceImpl adminService;

	private User user;

	private User userRequest;

	@BeforeEach

	void setUp() {

		user = new User();

		user.setId(1L);

		user.setUsername("john_doe");

		user.setEmail("john@example.com");

		user.setPassword("encodedPassword");

		user.setRole(Role.STUDENT);

		userRequest = new User();

		userRequest.setUsername("jane_smith");

		userRequest.setEmail("jane@example.com");

		userRequest.setPassword("plainPassword");

		userRequest.setRole(Role.TEACHER);

	}

	// Test Cases for getAllUsers

	@Test

	void getAllUsers_WhenUsersExist_ShouldReturnUserList() {

		// Arrange

		List<User> expectedUsers = Arrays.asList(user);

		when(userRepo.findAll()).thenReturn(expectedUsers);

		// Act

		List<User> result = adminService.getAllUsers();

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(user.getId(), result.get(0).getId());

		verify(userRepo, times(1)).findAll();

	}

	@Test

	void getAllUsers_WhenNoUsersExist_ShouldReturnEmptyList() {

		// Arrange

		when(userRepo.findAll()).thenReturn(Arrays.asList());

		// Act

		List<User> result = adminService.getAllUsers();

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(userRepo, times(1)).findAll();

	}

	// Test Cases for createUser

	@Test

	void createUser_WithValidUser_ShouldReturnSavedUser() {

		// Arrange

		String encodedPassword = "encodedPassword123";

		when(passwordEncoder.encode(anyString())).thenReturn(encodedPassword);

		when(userRepo.save(any(User.class))).thenAnswer(invocation -> {

			User savedUser = invocation.getArgument(0);

			savedUser.setId(2L);

			return savedUser;

		});

		// Act

		User result = adminService.createUser(userRequest);

		// Assert

		assertNotNull(result);

		assertEquals(userRequest.getUsername(), result.getUsername());

		assertEquals(userRequest.getEmail(), result.getEmail());

		assertEquals(encodedPassword, result.getPassword());

		assertEquals(userRequest.getRole(), result.getRole());

		verify(passwordEncoder, times(1)).encode("plainPassword");

		verify(userRepo, times(1)).save(any(User.class));

	}

	@Test

	void createUser_WithNullUser_ShouldThrowException() {

		// Act & Assert

		assertThrows(NullPointerException.class, () -> {

			adminService.createUser(null);

		});

	}

	@Test

	void createUser_WithNullPassword_ShouldEncodeNullPassword() {

		// Arrange

		userRequest.setPassword(null);

		when(passwordEncoder.encode(isNull())).thenReturn("encodedNullPassword");

		when(userRepo.save(any(User.class))).thenReturn(userRequest);

		// Act

		User result = adminService.createUser(userRequest);

		// Assert

		assertNotNull(result);

		verify(passwordEncoder, times(1)).encode(null);

	}

	@Test

	void createUser_WithEmptyPassword_ShouldEncodeEmptyPassword() {

		// Arrange

		userRequest.setPassword("");

		when(passwordEncoder.encode(anyString())).thenReturn("encodedEmptyPassword");

		when(userRepo.save(any(User.class))).thenReturn(userRequest);

		// Act

		User result = adminService.createUser(userRequest);

		// Assert

		assertNotNull(result);

		verify(passwordEncoder, times(1)).encode("");

	}

	// Test Cases for updateUser

	@Test

	void updateUser_WithValidIdAndFields_ShouldReturnUpdatedUser() {

		// Arrange

		Long userId = 1L;

		Map<String, String> updateFields = new HashMap<>();

		updateFields.put("username", "updated_username");

		updateFields.put("email", "updated@example.com");

		updateFields.put("role", "TEACHER");

		when(userRepo.findById(userId)).thenReturn(Optional.of(user));

		when(userRepo.save(any(User.class))).thenReturn(user);

		// Act

		User result = adminService.updateUser(userId, updateFields);

		// Assert

		assertNotNull(result);

		assertEquals("updated_username", result.getUsername());

		assertEquals("updated@example.com", result.getEmail());

		assertEquals(Role.TEACHER, result.getRole());

		verify(userRepo, times(1)).findById(userId);

		verify(userRepo, times(1)).save(user);

	}

	@Test

	void updateUser_WithPartialFields_ShouldUpdateOnlyProvidedFields() {

		// Arrange

		Long userId = 1L;

		Map<String, String> updateFields = new HashMap<>();

		updateFields.put("username", "updated_username");

		// email and role not provided

		when(userRepo.findById(userId)).thenReturn(Optional.of(user));

		when(userRepo.save(any(User.class))).thenReturn(user);

		// Act

		User result = adminService.updateUser(userId, updateFields);

		// Assert

		assertNotNull(result);

		assertEquals("updated_username", result.getUsername());

		assertEquals("john@example.com", result.getEmail()); // original email preserved

		assertEquals(Role.STUDENT, result.getRole()); // original role preserved

		verify(userRepo, times(1)).findById(userId);

		verify(userRepo, times(1)).save(user);

	}

	@Test

	void updateUser_WithOnlyRoleUpdate_ShouldUpdateOnlyRole() {

		// Arrange

		Long userId = 1L;

		Map<String, String> updateFields = new HashMap<>();

		updateFields.put("role", "TEACHER");

		when(userRepo.findById(userId)).thenReturn(Optional.of(user));

		when(userRepo.save(any(User.class))).thenReturn(user);

		// Act

		User result = adminService.updateUser(userId, updateFields);

		// Assert

		assertNotNull(result);

		assertEquals("john_doe", result.getUsername()); // original username preserved

		assertEquals("john@example.com", result.getEmail()); // original email preserved

		assertEquals(Role.TEACHER, result.getRole()); // role updated

		verify(userRepo, times(1)).findById(userId);

		verify(userRepo, times(1)).save(user);

	}

	@Test

	void updateUser_WithNonExistingId_ShouldThrowException() {

		// Arrange

		Long nonExistingId = 999L;

		Map<String, String> updateFields = new HashMap<>();

		updateFields.put("username", "new_username");

		when(userRepo.findById(nonExistingId)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			adminService.updateUser(nonExistingId, updateFields);

		});

		verify(userRepo, times(1)).findById(nonExistingId);

		verify(userRepo, never()).save(any(User.class));

	}

	@Test

	void updateUser_WithInvalidRole_ShouldThrowException() {

		// Arrange

		Long userId = 1L;

		Map<String, String> updateFields = new HashMap<>();

		updateFields.put("role", "INVALID_ROLE");

		when(userRepo.findById(userId)).thenReturn(Optional.of(user));

		// Act & Assert

		assertThrows(IllegalArgumentException.class, () -> {

			adminService.updateUser(userId, updateFields);

		});

		verify(userRepo, times(1)).findById(userId);

		verify(userRepo, never()).save(any(User.class));

	}

	@Test

	void updateUser_WithEmptyUpdateFields_ShouldReturnOriginalUser() {

		// Arrange

		Long userId = 1L;

		Map<String, String> emptyFields = new HashMap<>();

		when(userRepo.findById(userId)).thenReturn(Optional.of(user));

		when(userRepo.save(any(User.class))).thenReturn(user);

		// Act

		User result = adminService.updateUser(userId, emptyFields);

		// Assert

		assertNotNull(result);

		assertEquals("john_doe", result.getUsername());

		assertEquals("john@example.com", result.getEmail());

		assertEquals(Role.STUDENT, result.getRole());

		verify(userRepo, times(1)).findById(userId);

		verify(userRepo, times(1)).save(user);

	}

	// Test Cases for deleteUser

	@Test

	void deleteUser_WithValidId_ShouldDeleteUser() {

		// Arrange

		Long userId = 1L;

		doNothing().when(userRepo).deleteById(userId);

		// Act

		adminService.deleteUser(userId);

		// Assert

		verify(userRepo, times(1)).deleteById(userId);

	}

	@Test

	void deleteUser_WithNonExistingId_ShouldStillCallDelete() {

		// Arrange

		Long nonExistingId = 999L;

		doNothing().when(userRepo).deleteById(nonExistingId);

		// Act

		adminService.deleteUser(nonExistingId);

		// Assert

		verify(userRepo, times(1)).deleteById(nonExistingId);

	}

	// Edge Case Tests

	@Test

	void createUser_WithVeryLongUsername_ShouldHandleCorrectly() {

		// Arrange

		String longUsername = "a".repeat(255);

		userRequest.setUsername(longUsername);

		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

		when(userRepo.save(any(User.class))).thenReturn(userRequest);

		// Act

		User result = adminService.createUser(userRequest);

		// Assert

		assertNotNull(result);

		assertEquals(longUsername, result.getUsername());

		verify(userRepo, times(1)).save(any(User.class));

	}

	@Test

	void updateUser_WithEmptyStrings_ShouldUpdateWithEmptyValues() {

		// Arrange

		Long userId = 1L;

		Map<String, String> updateFields = new HashMap<>();

		updateFields.put("username", "");

		updateFields.put("email", "");

		when(userRepo.findById(userId)).thenReturn(Optional.of(user));

		when(userRepo.save(any(User.class))).thenReturn(user);

		// Act

		User result = adminService.updateUser(userId, updateFields);

		// Assert

		assertNotNull(result);

		assertEquals("", result.getUsername());

		assertEquals("", result.getEmail());

		verify(userRepo, times(1)).findById(userId);

		verify(userRepo, times(1)).save(user);

	}

	@Test

	void getAllUsers_WithMultipleUsers_ShouldReturnAllUsers() {

		// Arrange

		User user2 = new User();

		user2.setId(2L);

		user2.setUsername("jane_doe");

		user2.setEmail("jane@example.com");

		user2.setRole(Role.TEACHER);

		List<User> expectedUsers = Arrays.asList(user, user2);

		when(userRepo.findAll()).thenReturn(expectedUsers);

		// Act

		List<User> result = adminService.getAllUsers();

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(userRepo, times(1)).findAll();

	}

}