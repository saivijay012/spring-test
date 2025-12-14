package com.vijay.demo.service;

import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;

@Component
public class SecretKeyProvider {
    private String secret;

    @PostConstruct
    public void init() {
        SecretKey key = Jwts.SIG.HS256.key().build();
        this.secret = Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public String getSecret() {
        return secret;
    }
}