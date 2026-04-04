package com.bank.auth.infrastructure.output.security;

import com.bank.auth.application.ports.out.JwtTokenPort;
import com.bank.auth.domain.model.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtSecurityAdapter implements JwtTokenPort {

    private final SecretKey key;

    public JwtSecurityAdapter(String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<String> generateToken(User user) {
        return Mono.fromCallable(() -> Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000)) // 1 hora
                .signWith(key)
                .compact());
    }
}
