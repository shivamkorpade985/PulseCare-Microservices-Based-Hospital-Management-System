package com.hms.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

@Component
public class TokenFilter extends AbstractGatewayFilterFactory<TokenFilter.Config>{

    @Value("${jwt.secret}")
    private String SECRET; // Replace with your actual secret key

    public TokenFilter(){
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain ) -> {
            // Implement your token validation logic here
        String path = exchange.getRequest().getPath().toString();
        if (path.equals("/user/login") || path.equals("/user/register")) {
            return chain.filter(exchange.mutate().request(r -> r.header("X-Secret-Key", "SECRET")).build());
        }

            // 1. Check Authorization header
            HttpHeaders headers = exchange.getRequest().getHeaders();
            if(!headers.containsKey(HttpHeaders.AUTHORIZATION)){
                 throw new RuntimeException("Missing Authorization Header");
                }

            // 2. Validate Bearer token
            String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                     throw new RuntimeException("Invalid Authorization Header");
                }

            // 3. Validate JWT (pseudo logic)
            String token = authHeader.substring(7);
                try{
                    Claims claims = Jwts.parser()
                            .setSigningKey(SECRET).parseClaimsJws(token).getBody();

                    exchange  = exchange.mutate().request(r -> r.header("X-Secret-Key", "SECRET")).build();
                } catch (Exception e) {
                    throw new RuntimeException("Token is Invalid");
                }
                return chain.filter(exchange);
            };
    }

    public static class Config {
        // Put the configuration properties
    }
}