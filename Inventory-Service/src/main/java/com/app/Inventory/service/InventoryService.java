package com.app.Inventory.service;

import com.app.Inventory.dto.InventoryResponseDTO;
import com.app.Inventory.entity.Inventory;
import com.app.Inventory.repository.InventoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public InventoryResponseDTO reduceStock(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found in inventory"));

        if (inventory.getStock() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
        }

        inventory.setStock(inventory.getStock() - quantity);
        inventoryRepository.save(inventory);

        return mapToDTO(inventory);
    }

    @Transactional
    public InventoryResponseDTO setupStock(Long productId, Integer initialStock) {
        Inventory inventory = inventoryRepository.findByProductId(productId).orElseGet(Inventory::new);
        inventory.setProductId(productId);
        inventory.setStock(initialStock);
        var response = mapToDTO(inventoryRepository.save(inventory));
        response.setMessage("Stock initialized");
        return response;
    }

    private InventoryResponseDTO mapToDTO(Inventory inventory) {
        InventoryResponseDTO dto = new InventoryResponseDTO();
        dto.setProductId(inventory.getProductId());
        dto.setRemainingStock(inventory.getStock());
        dto.setMessage("Stock reduced successfully");
        return dto;
    }
}
