package com.shopspring.shopspring.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * CATEGORY ENTITY
 * Maps to "categories" table in MySQL.
 * One Category has MANY Products.
 */
@Entity
@Table(name = "categories")
@Data               // Lombok: generates getters, setters, toString, equals, hashCode
@NoArgsConstructor  // generates no-arg constructor
@AllArgsConstructor // generates constructor with all fields
public class Category {
	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT
	    private Long id;
	 
	    @Column(name = "name", nullable = false, unique = true, length = 50)
	    private String name;
	 
	    @Column(name = "description", length = 255)
	    private String description;
	    
	    // ONE Category -> MANY Products
	    // mappedBy = "category" = the Product.category field owns the FK
	    // cascade ALL = if category deleted, delete its products too
	    // fetch LAZY = load products only when accessed (better performance)
	    @OneToMany(mappedBy = "category",cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	    private List<Product> products;
}
