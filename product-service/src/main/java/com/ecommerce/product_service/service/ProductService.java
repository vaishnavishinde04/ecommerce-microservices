package com.ecommerce.product_service.service;

import com.ecommerce.product_service.client.InventoryClient;
import com.ecommerce.product_service.dto.InventorySetupDTO;
import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.ProductResponseDTO;
import com.ecommerce.product_service.dto.ProductUpdate;
import com.ecommerce.product_service.entity.Category;
import com.ecommerce.product_service.entity.Product;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.repository.CategoryRepository;
import com.ecommerce.product_service.repository.ProductRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.cache.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryClient inventoryClient;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, InventoryClient inventoryClient) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryClient = inventoryClient;
    }

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(category);
        Product saved = productRepository.save(product);

        InventorySetupDTO dto = new InventorySetupDTO();
        dto.setInitialStock(request.getInitialStock());
        dto.setProductId(saved.getId());
        inventoryClient.setupStock(dto);

        return ProductMapper.mapToDTO(saved);
    }

    @Cacheable(cacheNames = "products", key = "#id")
    public ProductResponseDTO getProductById(Long id) {
        return currentPrice(id);
    }

    public ProductResponseDTO currentPrice(Long id) {
        return ProductMapper.mapToDTO(find(id));
    }

    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream().map(ProductMapper::mapToDTO).collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(cacheNames = "products", key = "#id")
    public ProductResponseDTO update(Long id, ProductUpdate request) {
        Product product = find(id);
        product.setName(request.name());
        product.setPrice(request.price());
        product.setDescription(request.description());
        product.setCategory(categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found")));
        return ProductMapper.mapToDTO(product);
    }

    @Transactional
    @CacheEvict(cacheNames = "products", key = "#id")
    public void delete(Long id) {
        productRepository.delete(find(id));
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }
}
