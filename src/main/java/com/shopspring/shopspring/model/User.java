package com.shopspring.shopspring.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * USER ENTITY
 * Maps to "users" table in MySQL.
 * One User can place MANY Orders.
 * Role enum controls access (USER vs ADMIN).
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	    @NotBlank(message = "First name is required")
	    @Column(name = "first_name", nullable = false, length = 50)
	    private String firstName;
	 
	    @NotBlank(message = "Last name is required")
	    @Column(name = "last_name", nullable = false, length = 50)
	    private String lastName;
	    
	    @Email(message = "Please provide a valid email address")
	    @NotBlank(message = "Email is required")
	    @Column(name = "email", nullable = false, unique = true)
	    private String email;
	    
	    @NotBlank(message = "Password is required")
	    @Column(name = "password", nullable = false)
	    private String password; // ALWAYS stored as BCrypt hash - NEVER plain text!
	    
	    @Column(name = "phone", length = 15)
	    private String phone;
	    
	 // ── Role Enum ──────────────────────────────────────────────────────
	    // Defines what each user is allowed to do
	    
	    public enum Role{
	    	USER,   // regular customer - can browse, buy
	        ADMIN   // admin - can add/edit/delete products
	    }
	    // EnumType.STRING stores "USER" or "ADMIN" as text in DB (not 0 or 1)
	    
	    @Enumerated(EnumType.STRING)
	    @Column(name="role",nullable = false)
	    private Role role=Role.USER;// default role is USER
	    
	    @Column(name = "enabled", nullable = false)
	    private boolean enabled = true; // can disable account without deleting
	    
	    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	    private List<Order> orders;
	
}