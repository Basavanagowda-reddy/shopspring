package com.shopspring.shopspring.service;

import java.util.List;

import com.shopspring.shopspring.dto.CategoryDTO;


/**
 * CATEGORY SERVICE INTERFACE
 */
public interface CategoryService {
    List<CategoryDTO> getAllCategories();
    CategoryDTO getCategoryById(Long id);
    CategoryDTO saveCategory(CategoryDTO categoryDTO);
    void deleteCategory(Long id);
}