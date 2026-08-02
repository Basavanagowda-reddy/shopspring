package com.shopspring.shopspring.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shopspring.shopspring.model.Category;


/**
 * CATEGORY REPOSITORY
 *
 * Extends JpaRepository<Category, Long>:
 *   - Category = the entity type
 *   - Long = the primary key type
 *
 * Spring Data JPA automatically generates the SQL implementation.
 * You write method signatures; Spring writes the SQL.
 */

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
	  // Spring generates: SELECT * FROM categories WHERE name = ?
	Optional<Category> findByName(String name);
	
	// Spring generates: SELECT COUNT(*) FROM categories WHERE name = ?
	boolean existsByName(String name);
}
