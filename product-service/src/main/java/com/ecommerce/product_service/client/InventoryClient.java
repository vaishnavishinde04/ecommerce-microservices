package com.ecommerce.product_service.client;

import com.ecommerce.product_service.dto.InventoryResponseDTO;
import com.ecommerce.product_service.dto.InventorySetupDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @PostMapping("/inventory/setup")
    InventoryResponseDTO setupStock(@RequestBody InventorySetupDTO request);
}
