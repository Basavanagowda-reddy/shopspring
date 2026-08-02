package com.shopspring.shopspring.dto;

import org.springframework.stereotype.Component;

import com.shopspring.shopspring.model.Product;

/**
 * PRODUCT MAPPER
 *
 * Converts between Product (Entity) and ProductDTO.
 * Think of it as a translator between two languages:
 *   - Entity speaks "database"
 *   - DTO speaks "web/API"
 *
 * @Component = Spring creates and manages this as a bean.
 * Inject it with @Autowired or constructor injection.
 */
@Component
public class ProductMapper {
 
    /**
     * Entity → DTO
     * Used when READING data from DB to send to view / React frontend.
     */
    public ProductDTO toDTO(Product product) {
        if (product == null) return null;
 
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setImageUrl(product.getImageUrl());
        dto.setActive(product.isActive());
 
        // Only include category data if the product has a category
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
 
        return dto;
    }
 
    /**
     * DTO → Entity
     * Used when SAVING form data from the web to the database.
     * Note: Category is NOT set here - it's resolved in the Service layer
     *       because we need to look it up from the DB by categoryId.
     */
    public Product toEntity(ProductDTO dto) {
        if (dto == null) return null;
 
        Product product = new Product();
        product.setId(dto.getId()); // null = INSERT, non-null = UPDATE
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStockQuantity(dto.getStockQuantity());
        product.setImageUrl(dto.getImageUrl());
        product.setActive(dto.isActive());
        // Category is set separately in ProductServiceImpl.saveProduct()
 
        return product;
    }
}