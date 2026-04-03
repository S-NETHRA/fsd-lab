package com.example.orderservice.controller;

import com.example.orderservice.client.PaymentFeignClient;
import com.example.orderservice.model.OrderRequest;
import com.example.orderservice.model.OrderResponse;
import com.example.orderservice.model.PaymentRequest;
import com.example.orderservice.model.PaymentResponse;
import feign.FeignException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final PaymentFeignClient paymentFeignClient;
    private final AtomicLong sequence = new AtomicLong(1000);
    private final List<OrderResponse> orders = new ArrayList<>();

    public OrderController(PaymentFeignClient paymentFeignClient) {
        this.paymentFeignClient = paymentFeignClient;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        Long orderId = sequence.incrementAndGet();

        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setOrderId(orderId);
        paymentRequest.setAmount(request.getAmount());
        paymentRequest.setCurrency(request.getCurrency());

        PaymentResponse paymentResponse;
        try {
            paymentResponse = paymentFeignClient.processPayment(paymentRequest);
        } catch (FeignException ex) {
            HttpHeaders headers = new HttpHeaders();
            headers.add("X-Order-Id", String.valueOf(orderId));
            return new ResponseEntity<>(null, headers, HttpStatus.BAD_GATEWAY);
        }

        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setOrderId(orderId);
        orderResponse.setCustomerName(request.getCustomerName());
        orderResponse.setAmount(request.getAmount());
        orderResponse.setCurrency(request.getCurrency());
        orderResponse.setPayment(paymentResponse);
        orderResponse.setOrderStatus(
                "SUCCESS".equalsIgnoreCase(paymentResponse.getStatus()) ? "CONFIRMED" : "PAYMENT_FAILED");

        orders.add(orderResponse);
        return new ResponseEntity<>(orderResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orders);
    }
}
