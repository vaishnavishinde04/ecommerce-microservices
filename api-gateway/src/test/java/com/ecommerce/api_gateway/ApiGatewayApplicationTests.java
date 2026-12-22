package com.ecommerce.api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.*;

@ActiveProfiles("test")
@SpringBootTest
class ApiGatewayApplicationTests {

    @Autowired ApplicationContext context;
    @Autowired RouteLocator routes;

    @Test
    void routesCartAndOrdersAndBlocksCustomerWritesToCatalog() {
        var ids = routes.getRoutes().map(route -> route.getId()).collectList().block();
        assertThat(ids).contains("cart-service", "order-service", "product-service", "inventory-service", "customer-service");
        var client = WebTestClient.bindToApplicationContext(context).apply(springSecurity()).build();
        client.get().uri("/cart/1").exchange().expectStatus().isUnauthorized();
        client.get().uri("/orders").header("Authorization", "Bearer invalid").exchange().expectStatus().isUnauthorized();
        var customer = client.mutateWith(mockJwt().authorities(new SimpleGrantedAuthority("SCOPE_CUSTOMER")));
        customer.post().uri("/products").exchange().expectStatus().isForbidden();
        customer.get().uri("/internal/carts/1").exchange().expectStatus().isForbidden();
    }

}
