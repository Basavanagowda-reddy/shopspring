package com.shopspring.shopspring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Controller  → DTO  → Service → Entity → Database
//← DTO  ←


/**
 * CATEGORY DATA TRANSFER OBJECT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {
	
	
	 private Long id;
	 
	 @NotBlank(message = "Category name  is required")
	 @Size(max = 50, message = "Name cannot exceed 50 characters")
	 private String name;
	 
	 private String Description;
	 
	 private int productCount;
	 // how many products belong to this category
	 
}