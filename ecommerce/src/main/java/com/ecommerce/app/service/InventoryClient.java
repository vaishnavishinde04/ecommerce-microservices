package com.ecommerce.app.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.ecommerce.app.dto.InventoryRequestDTO;
import com.ecommerce.app.dto.InventoryResponseDTO;

@Service
public class InventoryClient {

    private final WebClient webClient;

    public InventoryClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
        		.baseUrl("http://inventory-service")
                .build();
    }

    public InventoryResponseDTO reduceStock(Long productId, Integer quantity) {
        InventoryRequestDTO request = new InventoryRequestDTO();
        request.setProductId(productId);
        request.setQuantity(quantity);

        return webClient.post()
                .uri("/inventory/reduce")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(InventoryResponseDTO.class)
                .block();
    }
}