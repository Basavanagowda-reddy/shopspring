package com.shopspring.shopspring.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shopspring.shopspring.model.User;


/**
 * USER REPOSITORY
 *
 * Key method: findByEmail() is called by Spring Security
 * at every login attempt to look up the user.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
 
	// Used by CustomUserDetailsService at login
    // SELECT * FROM users WHERE email = ?
	Optional<User> findByEmail(String email);
	
	// Used at registration to check for duplicate emails
    // SELECT COUNT(*) FROM users WHERE email = ? -> boolean
	
	boolean existsByEmail(String email);
	
	 // Get all users with a specific role
    // SELECT * FROM users WHERE role = ?
	List<User> findByRole(User.Role role);
	
}
