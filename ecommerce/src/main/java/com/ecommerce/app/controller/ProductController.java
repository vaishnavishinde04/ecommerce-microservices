package com.ecommerce.app.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.app.dto.ProductRequestDTO;
import com.ecommerce.app.dto.ProductResponseDTO;
import com.ecommerce.app.dto.ProductSearchDTO;
import com.ecommerce.app.entity.ProductStatus;
import com.ecommerce.app.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@PostMapping
	public ProductResponseDTO saveProduct(@Valid @RequestBody ProductRequestDTO dto) {
		return productService.saveProduct(dto);
	}

	
	@GetMapping("/{id}")
	public ProductResponseDTO getProductById(@PathVariable Long id) {
		return productService.getProductById(id);
	}

//	@GetMapping
//	public Page<ProductResponseDTO> getAllProducts(@RequestParam(defaultValue = "0") int page,
//			@RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "id") String sortBy) {
//		return productService.getAllProducts(page, size, sortBy);
//	}

	@GetMapping
	public Page<ProductResponseDTO> getProducts(
	        @RequestParam(required = false) String name,
	        @RequestParam(required = false) Double minPrice,
	        @RequestParam(required = false) Double maxPrice,
	        @RequestParam(required = false) ProductStatus status,
	        @RequestParam(required = false) Boolean inStockOnly,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "id") String sortBy,
	        @RequestParam(defaultValue = "asc") String direction) {
		
		ProductSearchDTO filters = new ProductSearchDTO();

	    filters.setName(name);
	    filters.setMinPrice(minPrice);
	    filters.setMaxPrice(maxPrice);
	    filters.setStatus(status);
	    filters.setInStockOnly(inStockOnly);

	    return productService.getProducts(
	            filters,
	            page,
	            size,
	            sortBy,
	            direction
	    );
	}
	
	@PatchMapping("/{id}")
	public ProductResponseDTO updateProduct(@PathVariable Long id, @RequestBody ProductRequestDTO dto) {
		return productService.updateProduct(id, dto);
	}

	@DeleteMapping("/{id}")
	public void deleteProduct(@PathVariable Long id) {
		productService.deleteProduct(id);
	}

	@GetMapping("/search")
	public Page<ProductResponseDTO> searchProducts(@RequestParam String keyword,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String direction) {
		Page<ProductResponseDTO> products = productService.searchProducts(keyword, page, size, sortBy, direction);
		return products;
	}
	
//	@GetMapping("/search/filter")
//	public Page<ProductResponseDTO> filterProducts(
//			@RequestParam(required = false) String keyword,
//			@RequestParam(required = false) Double minPrice,
//			@RequestParam(required = false) Double maxPrice,
//			@RequestParam(required = false) ProductStatus status,
//			@RequestParam(defaultValue = "0") int page,
//			@RequestParam(defaultValue = "5") int size,
//			@RequestParam(defaultValue = "id") String sortBy,
//			@RequestParam(defaultValue = "asc") String direction) {
//
//		return productService.filterProducts(keyword, minPrice, maxPrice, status, page, size, sortBy, direction);
//	}

}