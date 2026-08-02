package com.shopspring.shopspring.rest;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopspring.shopspring.dto.UserDTO;
import com.shopspring.shopspring.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
* AUTH REST CONTROLLER
*
* Handles authentication for the React frontend.
* React calls these endpoints for registration and login.
*
* Principal = currently logged-in user (injected by Spring Security).
* principal.getName() returns the username (email in our case).
*
* record LoginRequest = compact Java 16+ class for the request body.
*   Equivalent to a DTO class with only a constructor and getters.
*/
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthRestController {

   private final UserService userService;

   // ── REGISTER: POST /api/auth/register ────────────────────────────
   @PostMapping("/register")
   public ResponseEntity<UserDTO> register(
           @Valid @RequestBody UserDTO userDTO) {

       UserDTO created = userService.registerUser(userDTO);
       return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201
   }

   // ── LOGIN: POST /api/auth/login ───────────────────────────────────
   @PostMapping("/login")
   public ResponseEntity<Map<String, Object>> login(
           @RequestBody LoginRequest request) {

       // In a full JWT implementation:
       // 1. Authenticate credentials
       // 2. Generate JWT token
       // 3. Return token + user info
       // Spring Security handles credential checking via CustomUserDetailsService
       String token = userService.login(request.email(), request.password());
       UserDTO user = userService.findByEmailDTO(request.email());

       return ResponseEntity.ok(Map.of(
               "token", token,
               "user",  user
       ));
   }

   // ── GET CURRENT USER: GET /api/auth/me ───────────────────────────
   // Principal is automatically injected by Spring Security
   @GetMapping("/me")
   public ResponseEntity<UserDTO> getCurrentUser(Principal principal) {
       // principal.getName() = currently logged-in user's email
       UserDTO user = userService.findByEmailDTO(principal.getName());
       return ResponseEntity.ok(user);
   }

   // ── Java Record: compact request body class ───────────────────────
   // record = immutable class with constructor, getters, equals, hashCode, toString
   // replaces: class LoginRequest { private String email; private String password; ... }
   public record LoginRequest(String email, String password) {}
}
