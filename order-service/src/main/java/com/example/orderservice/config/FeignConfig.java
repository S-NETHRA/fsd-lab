package com.example.orderservice.config;

import com.example.orderservice.client.PaymentFeignClient;
import feign.Feign;
import feign.jackson.JacksonDecoder;
import feign.jackson.JacksonEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    @Bean
    public PaymentFeignClient paymentFeignClient(
            @Value("${payment.service.base-url:http://localhost:8083}") String baseUrl) {
        return Feign.builder()
                .encoder(new JacksonEncoder())
                .decoder(new JacksonDecoder())
                .target(PaymentFeignClient.class, baseUrl);
    }
}