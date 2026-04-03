package com.example.paymentservice.controller;

import com.example.paymentservice.model.PaymentRequest;
import com.example.paymentservice.model.PaymentResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();
        response.setPaymentId(UUID.randomUUID().toString());
        response.setOrderId(request.getOrderId());

        if (request.getAmount() != null && request.getAmount() > 0) {
            response.setStatus("SUCCESS");
            response.setMessage("Payment processed successfully");
        } else {
            response.setStatus("FAILED");
            response.setMessage("Payment failed due to invalid amount");
        }

        return ResponseEntity.ok(response);
    }
}
