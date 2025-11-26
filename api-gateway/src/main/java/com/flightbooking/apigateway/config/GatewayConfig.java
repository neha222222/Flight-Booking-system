package com.flightbooking.apigateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r.path("/api/auth/**")
                        .uri("http://localhost:8081"))
                .route("booking-service", r -> r.path("/api/bookings/**")
                        .uri("http://localhost:8082"))
                .route("payment-service", r -> r.path("/api/payments/**")
                        .uri("http://localhost:8083"))
                .route("notification-service", r -> r.path("/api/notifications/**")
                        .uri("http://localhost:8084"))
                .build();
    }
}
