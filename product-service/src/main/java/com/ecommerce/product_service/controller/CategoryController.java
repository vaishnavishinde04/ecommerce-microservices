package com.ecommerce.product_service.controller;

import com.ecommerce.product_service.dto.CategoryRequestDTO;
import com.ecommerce.product_service.entity.Category;
import com.ecommerce.product_service.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Category createCategory(@Valid @RequestBody CategoryRequestDTO request) {
        return categoryService.createCategory(request);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/bulk")
    public List<Category> createCategories(@RequestBody @NotEmpty List<@Valid @NotNull CategoryRequestDTO> requests) {
        return requests.stream()
                .map(categoryService::createCategory)
                .collect(Collectors.toList());
    }
}
