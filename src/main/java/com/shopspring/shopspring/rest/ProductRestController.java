package com.shopspring.shopspring.rest;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopspring.shopspring.dto.ProductDTO;
import com.shopspring.shopspring.service.CategoryService;
import com.shopspring.shopspring.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * PRODUCT REST CONTROLLER
 *
 * @RestController = @Controller + @ResponseBody
 *   All methods return JSON (not view names).
 *   Used by React frontend and Postman for API testing.
 *
 * KEY DIFFERENCES from ProductController (MVC):
 *   MVC:  @ModelAttribute reads HTML form fields
 *   REST: @RequestBody reads JSON body
 *
 *   MVC:  returns String view name ("products/list")
 *   REST: returns ResponseEntity<T> with JSON body
 *
 * ResponseEntity<T>:
 *   Wraps the response body + HTTP status code.
 *   ResponseEntity.ok(data)  = 200 OK
 *   ResponseEntity.status(201).body(data) = 201 Created
 *   ResponseEntity.noContent().build()    = 204 No Content
 */
@RestController
@RequestMapping("/api/products") // base URL for all REST product endpoints
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // allow React (different port) to call this API
public class ProductRestController {
 
    private final ProductService  productService;
    private final CategoryService categoryService;
 
    // ── GET ALL: GET /api/products?page=0&size=8&sort=name ────────────
    @GetMapping 
    public ResponseEntity<Page<ProductDTO>> getAllProducts(
            @RequestParam(defaultValue = "0")    int    page,
            @RequestParam(defaultValue = "8")    int    size,
            @RequestParam(defaultValue = "name") String sort) {
 
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        return ResponseEntity.ok(productService.getProductsPage(pageable)); // 200 OK
    }
 
    // ── SEARCH: GET /api/products/search?keyword=phone ────────────────
    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(
            @RequestParam String keyword) {
 
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }
 
    // ── GET BY CATEGORY: GET /api/products/category/{id} ─────────────
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDTO>> getByCategory(
            @PathVariable Long categoryId) {
 
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId));
    }
 
    // ── GET ONE: GET /api/products/{id} ──────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
 
    // ── CREATE: POST /api/products  (ADMIN only) ─────────────────────
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") // only ADMIN role can create products
    public ResponseEntity<ProductDTO> createProduct(
            // @RequestBody reads the JSON from the HTTP request body
            // @Valid triggers validation rules on ProductDTO
            @Valid @RequestBody ProductDTO productDTO) {
 
        ProductDTO created = productService.saveProduct(productDTO);
        // Return 201 Created (not 200 OK) for successful resource creation
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
 
    // ── UPDATE: PUT /api/products/{id}  (ADMIN only) ─────────────────
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
 
        return ResponseEntity.ok(productService.updateProduct(id, productDTO));
    }
 
    // ── DELETE: DELETE /api/products/{id}  (ADMIN only) ──────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id); // soft delete
        // Return 204 No Content - success with empty response body
        return ResponseEntity.noContent().build();
    }
}
