package com.ecommerce.app.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.app.specification.ProductSpecification;
import com.ecommerce.app.dto.ProductRequestDTO;
import com.ecommerce.app.dto.ProductResponseDTO;
import com.ecommerce.app.dto.ProductSearchDTO;
import com.ecommerce.app.entity.Category;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.entity.ProductStatus;
import com.ecommerce.app.repository.CategoryRepository;
import com.ecommerce.app.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public ProductResponseDTO saveProduct(ProductRequestDTO dto) {

        Product product = new Product();
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setDescription(dto.getDescription());
        product.setStatus(dto.getStatus());
        
        List<Category> categories = categoryRepository.findAllById(dto.getCategoryIds());
        
        if(categories.size() != dto.getCategoryIds().size()) {
        	throw new RuntimeException("Some categories not found");
        }
        
        product.setCategories(categories);
        System.out.println(dto.getCategoryIds());
        Product saved = productRepository.save(product);

        return mapToDTO(saved);
    }

    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        return mapToDTO(product);
    }

//    public Page<ProductResponseDTO> getAllProducts(int page, int size, String sortBy) {
//    	
//    	Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
//    	Page<Product> productPage = productRepository.findAll(pageable);
//    	
////        return productRepository.findAll()
////                .stream()
////                .map(this::mapToDTO)
////                .collect(Collectors.toList());
//    	return productPage.map(this::mapToDTO);
//    }

    public Page<ProductResponseDTO> getProducts(ProductSearchDTO filters, int page, int size, String sortBy, String direction) {
    	
    	Specification<Product> spec = Specification.
    			where(ProductSpecification.hasName(filters.getName()))
    			.and(ProductSpecification.hasMaxPrice(filters.getMaxPrice()))
    			.and(ProductSpecification.hasMinPrice(filters.getMinPrice()))
    			.and(ProductSpecification.hasStatus(filters.getStatus()))
    			.and(ProductSpecification.hasCategory(filters.getCategoryId()));
    	if (Boolean.TRUE.equals(filters.getInStockOnly())) {
            spec = spec.and(ProductSpecification.isInStock());
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findAll(spec, pageable)
                .map(this::mapToDTO);
    }
    
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        existing.setName(dto.getName());
        existing.setPrice(dto.getPrice());
        existing.setStock(dto.getStock());
        existing.setDescription(dto.getDescription());
        existing.setStatus(dto.getStatus());
        
        List<Category> categories = categoryRepository.findAllById(dto.getCategoryIds());
        existing.setCategories(categories);
        
        return mapToDTO(productRepository.save(existing));
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    public Page<ProductResponseDTO> searchProducts(String keyword, int Page, int size, String sortBy, String direction) {
    	
    	Sort sort = direction.equalsIgnoreCase("desc")
    			? Sort.by(sortBy).descending()
    			: Sort.by(sortBy).ascending();
    	Pageable pageable= PageRequest.of(Page, size, sort);
    	Page<Product> productPage = productRepository.findByNameContainingIgnoreCase(keyword, pageable);
    	return productPage.map(this::mapToDTO);
    }
    
//	public Page<ProductResponseDTO> filterProducts(String keyword, Double minPrice, Double maxPrice,
//			ProductStatus status, int page, int size, String sortBy, String direction) {
//
//		Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
//
//		Pageable pageable = PageRequest.of(page, size, sort);
//
//		Specification<Product> spec = Specification.where(ProductSpecification.hasKeyword(keyword))
//				.and(ProductSpecification.hasMinPrice(minPrice)).and(ProductSpecification.hasMaxPrice(maxPrice))
//				.and(ProductSpecification.hasStatus(status));
//		
//		Page<Product> productPage = productRepository.findAll(spec, pageable);
//
//		return productPage.map(this::mapToDTO);
//	}

    private ProductResponseDTO mapToDTO(Product product) {

        ProductResponseDTO dto = new ProductResponseDTO();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setDescription(product.getDescription());
        dto.setStatus(product.getStatus());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        
        List<String> categoryNames = product.getCategories()
                .stream()
                .map(Category::getName)
                .toList();

        dto.setCategories(categoryNames);

        return dto;
    }
    
    public Page<ProductResponseDTO> getProductsByCategory(Long categoryId, int page, int size, String sortBy, String direction) {
    	Sort sort = direction.equalsIgnoreCase("desc")
    			? Sort.by(sortBy).descending()
    			:Sort.by(sortBy).ascending();
    	Pageable pageable = PageRequest.of(page, size, sort);
    	Page<Product> products= productRepository.findByCategories_id(categoryId, pageable);
    	return products.map(this::mapToDTO);
    }
}