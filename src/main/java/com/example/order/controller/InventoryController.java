package com.example.order.controller;

import com.example.order.model.ProductInventory;
import com.example.order.service.InventoryService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public Flux<ProductInventory> getAll() {
        return inventoryService.getAllInventory();
    }

    @GetMapping("/{productId}")
    public Mono<ProductInventory> getStock(@PathVariable Long productId) {
        return inventoryService.getStock(productId);
    }

    @PostMapping("/{productId}/add")
    public Mono<ProductInventory> addStock(@PathVariable Long productId, @RequestParam Integer quantity) {
        return inventoryService.updateStock(productId, quantity);
    }
}
