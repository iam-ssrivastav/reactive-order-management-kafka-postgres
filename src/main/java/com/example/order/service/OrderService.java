package com.example.order.service;

import com.example.order.dto.OrderRequestDTO;
import com.example.order.dto.OrderResponseDTO;
import com.example.order.kafka.OrderEventProducer;
import com.example.order.model.Order;
import com.example.order.model.OrderStatus;
import com.example.order.repository.InventoryRepository;
import com.example.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderEventProducer eventProducer;

    public OrderService(OrderRepository orderRepository,
            InventoryRepository inventoryRepository,
            OrderEventProducer eventProducer) {
        this.orderRepository = orderRepository;
        this.inventoryRepository = inventoryRepository;
        this.eventProducer = eventProducer;
    }

    public Mono<OrderResponseDTO> createOrder(OrderRequestDTO request) {
        return inventoryRepository.findByProductId(request.getProductId())
                .flatMap(inventory -> {
                    if (inventory.getAvailableQuantity() >= request.getQuantity()) {
                        Order order = new Order();
                        order.setCustomerId(request.getCustomerId());
                        order.setProductId(request.getProductId());
                        order.setQuantity(request.getQuantity());
                        order.setTotalPrice(inventory.getPrice() * request.getQuantity());
                        order.setStatus(OrderStatus.ACCEPTED);
                        order.setCreatedAt(LocalDateTime.now());

                        return orderRepository.save(order)
                                .doOnNext(savedOrder -> {
                                    // Deduct inventory (simplified for demo)
                                    inventory.setAvailableQuantity(
                                            inventory.getAvailableQuantity() - request.getQuantity());
                                    inventoryRepository.save(inventory).subscribe();

                                    // Produce Kafka Event
                                    eventProducer.sendOrderEvent("Order placed: " + savedOrder.getId());
                                })
                                .map(this::mapToResponse);
                    } else {
                        return Mono.error(new RuntimeException("Insufficient Inventory"));
                    }
                });
    }

    public Flux<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().map(this::mapToResponse);
    }

    public Mono<OrderResponseDTO> getOrderById(Long id) {
        return orderRepository.findById(id).map(this::mapToResponse);
    }

    private OrderResponseDTO mapToResponse(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setOrderId(order.getId());
        dto.setCustomerId(order.getCustomerId());
        dto.setProductId(order.getProductId());
        dto.setQuantity(order.getQuantity());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        return dto;
    }
}
