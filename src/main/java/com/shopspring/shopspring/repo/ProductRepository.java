package com.shopspring.shopspring.repo;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.shopspring.shopspring.model.Product;

/**
 * PRODUCT REPOSITORY
 *
 * Demonstrates every type of Spring Data query:
 *   1. DERIVED queries  - method name = SQL
 *   2. @Query JPQL      - Java Persistence Query Language
 *   3. @Query nativeQuery - real SQL
 *   4. @Modifying       - for UPDATE and DELETE
 *   5. Pagination       - Page<T> with Pageable
 */

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

	// ── 1. DERIVED QUERIES ─────────────────────────────────────────────
    // Spring reads the method name and generates the SQL automatically
 
    // SELECT * FROM products WHERE active = true
    List<Product> findByActiveTrue();
    
 // SELECT * FROM products WHERE active = true ORDER BY name ASC
    List<Product> findByActiveTrueOrderByNameAsc();
    
 // SELECT * FROM products WHERE category_id = ?
    List<Product> findByCategoryId(long categoryId);
    
    // SELECT * FROM products WHERE name LIKE '%?%' (case-insensitive)
    List<Product> findByNameContainingIgnoreCase(String keyword);
 
    // SELECT * FROM products WHERE price BETWEEN ? AND ?
    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);
 
    // SELECT COUNT(*) FROM products WHERE category_id = ?
    long countByCategoryId(Long categoryId);
 
    // SELECT COUNT(*) FROM products WHERE name = ?  -> returns boolean
    boolean existsByName(String name);
    
 // ── 2. PAGINATION ──────────────────────────────────────────────────
    // Returns a Page<Product> object with content + pagination metadata
    Page<Product> findByActiveTrue(Pageable pageable);
 
    // ── 3. CUSTOM JPQL (@Query) ────────────────────────────────────────
    // JPQL uses class/field names (Java), not table/column names (SQL)
 // @Param("kw") matches :kw in the query string
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :kw, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<Product> searchProducts(@Param("kw") String kw);
    
    @Query("SELECT p FROM Product p WHERE p.price <= :max AND p.active = true " +
            "ORDER BY p.price ASC")
     List<Product> findAffordableProducts(@Param("max") BigDecimal maxPrice);
    
    // ── 4. NATIVE SQL (nativeQuery = true) ────────────────────────────
    // nativeQuery = true means: run actual SQL, not JPQL
    @Query(value = "SELECT * FROM products WHERE stock_quantity < :threshold",
           nativeQuery = true)
    List<Product> findLowStockProducts(@Param("threshold") int threshold);
    
 // ── 5. MODIFYING QUERY (UPDATE / DELETE) ──────────────────────────
    // @Modifying is required for any non-SELECT query
    // @Transactional is also required on the calling service method
    @Modifying
    @Query("UPDATE Product p SET p.active = false WHERE p.id = :id")
    void softDeleteById(@Param("id") Long id);
  
    
}
