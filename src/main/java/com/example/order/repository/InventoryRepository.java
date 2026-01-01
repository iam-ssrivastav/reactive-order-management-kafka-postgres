package com.example.order.repository;

import com.example.order.model.ProductInventory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface InventoryRepository extends ReactiveCrudRepository<ProductInventory, Long> {
    Mono<ProductInventory> findByProductId(Long productId);
}
