package com.example.order.service;

import com.example.order.model.ProductInventory;
import com.example.order.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public Mono<ProductInventory> updateStock(Long productId, Integer quantity) {
        return inventoryRepository.findByProductId(productId)
                .flatMap(inventory -> {
                    inventory.setAvailableQuantity(inventory.getAvailableQuantity() + quantity);
                    return inventoryRepository.save(inventory);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    ProductInventory newInventory = new ProductInventory();
                    newInventory.setProductId(productId);
                    newInventory.setAvailableQuantity(quantity);
                    newInventory.setPrice(100.0); // Default price
                    return inventoryRepository.save(newInventory);
                }));
    }

    public Flux<ProductInventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Mono<ProductInventory> getStock(Long productId) {
        return inventoryRepository.findByProductId(productId);
    }
}
