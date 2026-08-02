package com.shopspring.shopspring.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopspring.shopspring.dto.ProductDTO;
import com.shopspring.shopspring.dto.ProductMapper;
import com.shopspring.shopspring.exception.ResourceNotFoundException;
import com.shopspring.shopspring.model.Category;
import com.shopspring.shopspring.model.Product;
import com.shopspring.shopspring.repo.CategoryRepository;
import com.shopspring.shopspring.repo.ProductRepository;
import com.shopspring.shopspring.service.ProductService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService{

	// These fields are final → Lombok generates constructor → Spring injects them
    private final ProductRepository  productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper      productMapper;
 
    // ── READ Operations ───────────────────────────────────────────────
 
    @Override
    @Transactional(readOnly = true) // read-only: no DB writes allowed
    public List<ProductDTO> getAllActiveProducts() {
        return productRepository.findByActiveTrue()  // DB query
                .stream()                             // Java 8 streams
                .map(productMapper::toDTO)            // Entity → DTO for each item
                .collect(Collectors.toList());        // collect back to List
    }
 
    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsPage(Pageable pageable) {
        // Page<Product> → Page<ProductDTO> using the map() method
        return productRepository.findByActiveTrue(pageable)
                .map(productMapper::toDTO);
    }
 
    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                // orElseThrow: if Optional is empty, throw this exception
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return productMapper.toDTO(product);
    }
 
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String keyword) {
        return productRepository.searchProducts(keyword)
                .stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
 
    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
    }
 
    // ── WRITE Operations ──────────────────────────────────────────────
 
    @Override
    @Transactional // full transaction for writes
    public ProductDTO saveProduct(ProductDTO productDTO) {
        // Step 1: Convert DTO to Entity
        Product product = productMapper.toEntity(productDTO);
 
        // Step 2: Resolve Category from ID
        // The DTO has categoryId (a number), we need the Category object
        if (productDTO.getCategoryId() != null) {
            Category category = categoryRepository
                    .findById(productDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category", productDTO.getCategoryId()));
            product.setCategory(category);
        }
 
        // Step 3: Save to DB (INSERT since id is null)
        Product saved = productRepository.save(product);
 
        // Step 4: Return saved entity as DTO
        return productMapper.toDTO(saved);
    }
 
    @Override
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        // Step 1: Fetch the EXISTING managed entity from DB
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
 
        // Step 2: Update only the changed fields (keep existing id and dates)
        existing.setName(productDTO.getName());
        existing.setDescription(productDTO.getDescription());
        existing.setPrice(productDTO.getPrice());
        existing.setStockQuantity(productDTO.getStockQuantity());
        existing.setImageUrl(productDTO.getImageUrl());
        existing.setActive(productDTO.isActive());
 
        // Step 3: Update category if provided
        if (productDTO.getCategoryId() != null) {
            Category category = categoryRepository
                    .findById(productDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category", productDTO.getCategoryId()));
            existing.setCategory(category);
        }
 
        // Step 4: save() on a managed entity = UPDATE (not INSERT)
        Product updated = productRepository.save(existing);
        return productMapper.toDTO(updated);
    }
 
    @Override
    @Transactional
    public void deleteProduct(Long id) {
        // Soft delete: mark as inactive instead of removing the DB row
        // This preserves order history - old orders still reference this product
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        product.setActive(false);
        productRepository.save(product);
    }
}
