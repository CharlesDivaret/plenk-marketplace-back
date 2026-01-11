package com.marketplace.pleenk_marketplace.controller;


import com.marketplace.pleenk_marketplace.dto.PaymentRequest;
import com.marketplace.pleenk_marketplace.dto.PaymentResponse;
import com.marketplace.pleenk_marketplace.model.Order;
import com.marketplace.pleenk_marketplace.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping("/create")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("Creating payment for product: {}", request.getProductId());
        PaymentResponse response = paymentService.createPayment(request);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/order/{orderId}")
    public ResponseEntity<Order> getOrder(@PathVariable Long orderId) {
        Order order = paymentService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }
}
