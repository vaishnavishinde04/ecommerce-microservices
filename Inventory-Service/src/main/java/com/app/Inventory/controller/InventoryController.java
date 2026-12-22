package com.app.Inventory.controller;

import com.app.Inventory.dto.InventoryRequestDTO;
import com.app.Inventory.dto.InventoryResponseDTO;
import com.app.Inventory.dto.InventorySetupDTO;
import com.app.Inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/reduce")
    public InventoryResponseDTO reduceStock(@Valid @RequestBody InventoryRequestDTO request) {
        return inventoryService.reduceStock(request.getProductId(), request.getQuantity());
    }

    @PostMapping("/setup")
    public InventoryResponseDTO setupStock(@Valid @RequestBody InventorySetupDTO request) {
        return inventoryService.setupStock(request.getProductId(), request.getInitialStock());
    }
}
