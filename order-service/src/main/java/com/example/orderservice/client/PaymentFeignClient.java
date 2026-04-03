package com.example.orderservice.client;

import com.example.orderservice.model.PaymentRequest;
import com.example.orderservice.model.PaymentResponse;
import feign.Headers;
import feign.RequestLine;

public interface PaymentFeignClient {

    @RequestLine("POST /payments/process")
    @Headers("Content-Type: application/json")
    PaymentResponse processPayment(PaymentRequest request);
}