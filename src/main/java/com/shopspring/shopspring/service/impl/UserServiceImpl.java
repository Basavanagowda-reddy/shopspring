package com.shopspring.shopspring.service.impl;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopspring.shopspring.dto.UserDTO;
import com.shopspring.shopspring.exception.ResourceNotFoundException;
import com.shopspring.shopspring.model.User;
import com.shopspring.shopspring.repo.UserRepository;
import com.shopspring.shopspring.service.UserService;

import lombok.RequiredArgsConstructor;

/**
* USER SERVICE IMPLEMENTATION
*
* Key responsibility: NEVER store plain-text passwords.
* Always hash with BCrypt before saving.
*/
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

   private final UserRepository  userRepository;
   private final PasswordEncoder passwordEncoder; // BCryptPasswordEncoder from SecurityConfig

   @Override
   @Transactional
   public UserDTO registerUser(UserDTO userDTO) {
       // Step 1: Check email is not already registered
       if (userRepository.existsByEmail(userDTO.getEmail())) {
           throw new RuntimeException("Email already registered: " + userDTO.getEmail());
       }

       // Step 2: Build User entity
       User user = new User();
       user.setFirstName(userDTO.getFirstName());
       user.setLastName(userDTO.getLastName());
       user.setEmail(userDTO.getEmail());
       user.setPhone(userDTO.getPhone());
       user.setRole(User.Role.USER); // default role

       // Step 3: Hash the password with BCrypt
       // NEVER store plain text: "pass123" → "$2a$10$Hf8e..."
       // BCrypt automatically adds a random salt - each hash is unique
       user.setPassword(passwordEncoder.encode(userDTO.getPassword()));

       // Step 4: Save to DB
       User saved = userRepository.save(user);
       return toDTO(saved);
   }

   @Override
   @Transactional(readOnly = true)
   public Optional<UserDTO> findByEmail(String email) {
       return userRepository.findByEmail(email).map(this::toDTO);
   }

   @Override
   @Transactional(readOnly = true)
   public UserDTO findByEmailDTO(String email) {
       User user = userRepository.findByEmail(email)
               .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
       return toDTO(user);
   }

   @Override
   public String login(String email, String password) {
       // In a real JWT implementation, this would:
       // 1. Load user from DB
       // 2. Verify password with BCrypt
       // 3. Generate and return JWT token
       // For simplicity in this practice project, Spring Security handles this.
       return "JWT_TOKEN_PLACEHOLDER";
   }

   // ── Private Helper ─────────────────────────────────────────────────
   private UserDTO toDTO(User user) {
       UserDTO dto = new UserDTO();
       dto.setId(user.getId());
       dto.setFirstName(user.getFirstName());
       dto.setLastName(user.getLastName());
       dto.setEmail(user.getEmail());
       dto.setPhone(user.getPhone());
       dto.setRole(user.getRole().name()); // enum → String
       // NEVER set dto.setPassword() here - don't expose hashed password
       return dto;
   }
}
