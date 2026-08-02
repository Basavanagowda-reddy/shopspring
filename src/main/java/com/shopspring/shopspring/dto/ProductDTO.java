package com.shopspring.shopspring.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PRODUCT DATA TRANSFER OBJECT
 *
 * WHY DTOs?
 * - Entity has DB annotations and internal fields
 * - DTO is a clean "form" for sending/receiving data via HTTP
 * - Validation lives here, not on the Entity
 * - We never expose the Entity directly to the web layer
 *
 * Used in:
 *   - GET response: send product info to Thymeleaf or React
 *   - POST/PUT request: receive form data to create/update product
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;     // null when creating, filled when editing
    
    @NotBlank(message = "Product name cannot be empty")
    @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
    private String name;
 
    private String description;
 
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;
 
    @Min(value = 0, message = "Stock quantity cannot be negative")
    private int stockQuantity;
 
    private String imageUrl;
 
    private boolean active = true;
    
 // Only the category ID is sent - not the entire Category object
    // This avoids sending unnecessary nested data
    private Long   categoryId;
    private String categoryName; // read-only: shown in list/detail views
}
