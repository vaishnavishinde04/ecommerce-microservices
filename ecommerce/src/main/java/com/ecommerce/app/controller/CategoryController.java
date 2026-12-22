package com.ecommerce.app.controller;

import com.ecommerce.app.service.ProductService;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.app.dto.CategoryRequestDTO;
import com.ecommerce.app.dto.CategoryResponseDTO;
import com.ecommerce.app.dto.ProductResponseDTO;
import com.ecommerce.app.service.CategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final ProductService productService;
	private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
		this.productService = productService;
    }

    @PostMapping
    public CategoryResponseDTO saveCategory(@Valid @RequestBody CategoryRequestDTO dto) {
        return categoryService.saveCategory(dto);
    }

    @GetMapping("/{id}")
    public CategoryResponseDTO getCategoryById(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @PatchMapping("/{id}")
    public CategoryResponseDTO updateCategory(@PathVariable Long id,
                                              @RequestBody CategoryRequestDTO dto) {
        return categoryService.updateCategory(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }

    @GetMapping
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryService.getAllCategories();
    }
    
    @GetMapping("/{id}/products")
    public Page<ProductResponseDTO> getProductsByCategory(
    		@PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction){
    	return productService.getProductsByCategory(id, page, size, sortBy, direction);
    }
}