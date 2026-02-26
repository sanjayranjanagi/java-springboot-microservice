package com.order_service.order_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WenClientConfig {

    @Bean
    public WebClient wenClient(){
        return WebClient.builder().build();
    }
}
