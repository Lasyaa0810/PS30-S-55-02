package com.travello.filter;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import reactor.core.publisher.Mono;

@Component
public class JwtValidationFilter implements GlobalFilter, Ordered {

    private final SecretKey secretKey;

    public JwtValidationFilter(
            @Value("${jwt.secret}") String secret) {

        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path =
                exchange.getRequest()
                        .getURI()
                        .getPath();

        String method =
                exchange.getRequest()
                        .getMethod()
                        .name();

        if (path.equals("/health") || path.startsWith("/actuator/")) {
            return chain.filter(exchange);
        }


        /*
         * =====================================================
         * 1. AUTH APIs
         *
         * Login and Register do NOT require JWT.
         * =====================================================
         */

        if (path.startsWith("/api/auth/")) {

            return chain.filter(exchange);
        }

        /*
         * =====================================================
         * 2. PUBLIC PACKAGE VIEWING
         *
         * Travelers can browse packages without logging in.
         *
         * GET /api/packages
         * GET /api/packages/{id}
         * =====================================================
         */

        if (path.startsWith("/api/packages")
                && method.equals("GET")) {

            return chain.filter(exchange);
        }

        /*
         * =====================================================
         * 3. PUBLIC HOTEL VIEWING
         *
         * Travelers can browse hotels without logging in.
         *
         * GET /api/hotels
         * GET /api/hotels/{id}
         * GET /api/hotels/destination/{destination}
         * =====================================================
         */

        if (path.startsWith("/api/hotels")
                && method.equals("GET")) {

            return chain.filter(exchange);
        }

        /*
         * =====================================================
         * 4. PUBLIC FLIGHT VIEWING
         *
         * Travelers can browse flights without logging in.
         *
         * GET /api/flights
         * GET /api/flights/{id}
         * GET /api/flights/search
         * =====================================================
         */

        if (path.startsWith("/api/flights")
                && method.equals("GET")) {

            return chain.filter(exchange);
        }

        /*
         * =====================================================
         * 5. EVERYTHING ELSE REQUIRES JWT
         *
         * Booking
         * Payment
         * Package creation/update/delete
         * Hotel creation/update/delete
         * Flight creation/update/delete
         * etc.
         * =====================================================
         */

        String authorizationHeader =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(HttpHeaders.AUTHORIZATION);

        /*
         * No Authorization header
         */

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            exchange.getResponse()
                    .setStatusCode(
                            HttpStatus.UNAUTHORIZED
                    );

            return exchange.getResponse()
                    .setComplete();
        }

        /*
         * Extract JWT
         */

        String token =
                authorizationHeader.substring(7);

        /*
         * Validate JWT
         */

        try {

            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);

            return chain.filter(exchange);

        } catch (Exception e) {

            exchange.getResponse()
                    .setStatusCode(
                            HttpStatus.UNAUTHORIZED
                    );

            return exchange.getResponse()
                    .setComplete();
        }
    }

    @Override
    public int getOrder() {

        return -1;
    }
}