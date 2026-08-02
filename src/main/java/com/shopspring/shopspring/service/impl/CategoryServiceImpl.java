package com.shopspring.shopspring.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopspring.shopspring.dto.CategoryDTO;
import com.shopspring.shopspring.exception.ResourceNotFoundException;
import com.shopspring.shopspring.model.Category;
import com.shopspring.shopspring.repo.CategoryRepository;
import com.shopspring.shopspring.repo.ProductRepository;
import com.shopspring.shopspring.service.CategoryService;

import lombok.RequiredArgsConstructor;

/**
 * CATEGORY SERVICE IMPL
 * BUG FIXED: N+1 query problem.
 * Old: c.getProducts().size() → lazy-load → N extra DB queries
 * Fix: productRepository.countByCategoryId(id) → 1 efficient query
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository  productRepository; // FIXED: added for count

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDTO getCategoryById(Long id) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        return toDTO(cat);
    }

    @Override
    @Transactional
    public CategoryDTO saveCategory(CategoryDTO dto) {
        Category category = new Category();
        category.setId(dto.getId());
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return toDTO(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", id);
        }
        categoryRepository.deleteById(id);
    }

    private CategoryDTO toDTO(Category c) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setDescription(c.getDescription());
        // FIXED: was c.getProducts().size() → N+1 problem
        dto.setProductCount((int) productRepository.countByCategoryId(c.getId()));
        return dto;
    }
}