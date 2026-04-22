package com.nit.orderservice.controller;

import com.nit.orderservice.service.OrderService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/{productId}")
    public Mono<String> getOrder(@PathVariable String productId) {
        return service.getOrderDetails(productId);
    }

    @PostMapping
    public Mono<String> createOrder(@RequestParam int productId) {
        return service.createOrder(productId);
    }
}
