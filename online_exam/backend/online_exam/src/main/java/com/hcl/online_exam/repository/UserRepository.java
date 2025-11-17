package com.hcl.online_exam.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

	boolean existsByUsername(String username);

	Optional<User> findByEmail(String email);
	List<User> findByRole(Role role);

//	Optional<User> findByUsername(String username);

	boolean existsByEmail(String email);
}
