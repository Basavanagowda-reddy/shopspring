package com.shopspring.shopspring.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.shopspring.shopspring.dto.ProductDTO;

/**
 * PRODUCT SERVICE INTERFACE
*
* WHY AN INTERFACE?
* - Defines the contract (what the service can do)
* - Implementation details are hidden in ProductServiceImpl
* - Makes testing easy: swap real impl with a mock
* - Follows the "program to an interface, not an implementation" principle
*
* Controllers depend on THIS interface, not the concrete class.
*/
public interface ProductService {

   // READ operations
   List<ProductDTO> getAllActiveProducts();
   Page<ProductDTO> getProductsPage(Pageable pageable);
   ProductDTO       getProductById(Long id);
   List<ProductDTO> searchProducts(String keyword);
   List<ProductDTO> getProductsByCategory(Long categoryId);

   // WRITE operations
   ProductDTO saveProduct(ProductDTO productDTO);
   ProductDTO updateProduct(Long id, ProductDTO productDTO);
   void       deleteProduct(Long id); // soft delete (active=false)
}