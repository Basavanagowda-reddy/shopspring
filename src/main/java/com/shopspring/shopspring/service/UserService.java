package com.shopspring.shopspring.service;

import java.util.Optional;

import com.shopspring.shopspring.dto.UserDTO;

//USER SERVICE INTERFACE
public interface UserService {
    UserDTO registerUser(UserDTO userDTO);
    Optional<UserDTO> findByEmail(String email);
    UserDTO findByEmailDTO(String email); // throws if not found
    String  login(String email, String password); // returns JWT token
}
