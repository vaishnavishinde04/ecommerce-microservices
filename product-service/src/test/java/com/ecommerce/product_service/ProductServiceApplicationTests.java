package com.ecommerce.product_service;

import com.ecommerce.product_service.client.InventoryClient;
import com.ecommerce.product_service.dto.*;
import com.ecommerce.product_service.entity.Category;
import com.ecommerce.product_service.repository.*;
import com.ecommerce.product_service.service.ProductService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@SpringBootTest
class ProductServiceApplicationTests {

    @Autowired ProductService products;
    @Autowired ProductRepository rows;
    @Autowired CategoryRepository categories;
    @Autowired StringRedisTemplate redis;
    @MockitoBean InventoryClient inventory;

    private ProductRequestDTO book() {
        Category category = new Category();
        category.setName("Books");
        var dto = new ProductRequestDTO();
        dto.setCategoryId(categories.save(category).getId());
        dto.setInitialStock(2);
        dto.setName("Algorithms");
        dto.setPrice(new BigDecimal("14.50"));
        return dto;
    }

    @Test
    void failedInventorySetupRollsBackProduct() {
        long before = rows.count();
        when(inventory.setupStock(any())).thenThrow(new IllegalStateException("offline"));
        assertThatThrownBy(() -> products.createProduct(book())).isInstanceOf(IllegalStateException.class);
        assertThat(rows.count()).isEqualTo(before);
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "REDIS_TEST", matches = "true")
    void cachesWithTtlAndEvictsAfterCommit() {
        var request = book();
        Long id = products.createProduct(request).getId();
        String key = "products::" + id;
        redis.delete(key);
        products.getProductById(id);
        assertThat(redis.getExpire(key)).isBetween(1L, 300L);
        assertThat(products.getProductById(id).getName()).isEqualTo("Algorithms");
        products.update(id, new ProductUpdate("Revised", null, request.getPrice(), request.getCategoryId()));
        assertThat(redis.hasKey(key)).isFalse();
        assertThat(products.getProductById(id).getName()).isEqualTo("Revised");
        products.delete(id);
        assertThat(redis.hasKey(key)).isFalse();
    }

}
