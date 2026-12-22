package com.ecommerce.app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.ecommerce.app.dto.CategoryRequestDTO;
import com.ecommerce.app.dto.CategoryResponseDTO;
import com.ecommerce.app.entity.Category;
import com.ecommerce.app.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponseDTO saveCategory(CategoryRequestDTO dto) {
        Category category = new Category();
        category.setName(dto.getName());

        return mapToDTO(categoryRepository.save(category));
    }

    public CategoryResponseDTO getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return mapToDTO(category);
    }

    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO dto) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        existing.setName(dto.getName());

        return mapToDTO(categoryRepository.save(existing));
    }

    public void deleteCategory(Long id) {
    	Category category = categoryRepository.findById(id)
    			.orElseThrow(() -> new RuntimeException("Category not found"));

    	category.getProducts().forEach(
    	    product -> product.getCategories().remove(category)
    	);

    	categoryRepository.delete(category);
    }

    private CategoryResponseDTO mapToDTO(Category category) {
        CategoryResponseDTO dto = new CategoryResponseDTO();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setCreatedAt(category.getCreatedAt());
        return dto;
    }
}