package com.ecommerce.cart_service;

import com.ecommerce.cart_service.client.ProductClient;
import com.ecommerce.cart_service.dto.ProductResponseDTO;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
class CartServiceApplicationTests {

    @Autowired WebApplicationContext context;
    @MockitoBean ProductClient products;

    @Test
    void validatesCartAndEnforcesJwtOwnership() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        var user = jwt().jwt(j -> j.subject("3")).authorities(new SimpleGrantedAuthority("SCOPE_CUSTOMER"));
        mvc.perform(get("/cart/3")).andExpect(status().isUnauthorized());
        mvc.perform(get("/cart/4").with(user)).andExpect(status().isForbidden());
        mvc.perform(get("/internal/carts/3").with(user)).andExpect(status().isForbidden());
        mvc.perform(post("/cart/add").with(user).contentType("application/json").content("""
                {"productId":1,"quantity":0}
                """)).andExpect(status().isBadRequest());
        mvc.perform(post("/cart/add").with(user).contentType("application/json").content("""
                {"customerId":4,"productId":1,"quantity":1}
                """)).andExpect(status().isForbidden());
        verifyNoInteractions(products);
        var item = new ProductResponseDTO();
        item.setId(1L);
        item.setName("Pen");
        item.setPrice(new BigDecimal("12.30"));
        when(products.getProduct(1L)).thenReturn(item);
        mvc.perform(post("/cart/add").with(user).contentType("application/json").content("""
                {"productId":1,"quantity":2}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.customerId").value(3))
                .andExpect(jsonPath("$.totalAmount").value(24.6));
    }

}
