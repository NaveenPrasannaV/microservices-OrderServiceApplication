package com.nit.orderservice.service;

import com.nit.orderservice.config.kafka.OrderEvent;
import com.nit.orderservice.config.kafka.OrderProducer;
import com.nit.orderservice.dao.OrderRepository;
import com.nit.orderservice.entity.OrderEntity;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
public class OrderService {


    private final WebClient webClient;
    private final OrderProducer orderProducer;
    private final OrderRepository repo;

    @Value("${custom.message}")
    private String message;

    public OrderService(WebClient webClient, OrderProducer orderProducer, OrderRepository repo) {
        this.webClient = webClient;
        this.orderProducer = orderProducer;
        this.repo = repo;
    }

    @CircuitBreaker(name = "inventory", fallbackMethod = "fallback")
    public Mono<String> getOrderDetails(String productId) {
        return webClient
                .get()
                .uri("http://localhost:8082/inventory/" + productId)
                .retrieve()
                .bodyToMono(String.class)
                .map(inventoryResponse -> message + " | " + inventoryResponse)
                .onErrorResume(ex -> fallback(productId, ex));
    }

//    public Mono<String> createOrder(String productId) {
//        OrderEvent event = new OrderEvent();
//        event.setOrderId(UUID.randomUUID().toString());
//        event.setProductId(productId);
//
//        orderProducer.sendOrder(event);
//        return Mono.just("Order created and event sent");
//    }

    public Mono<String> fallback(String productId, Throwable ex) {
        return Mono.just("Fallback: Inventory service unavailable");
    }

    @Transactional
    public Mono<String> createOrder(int productId) {
        OrderEntity order = new OrderEntity();
        order.setProductId(productId);
        repo.save(order);
        if (productId == 999) {
            throw new RuntimeException("fail");
        }
        return Mono.just("Order saved");
    }


}
