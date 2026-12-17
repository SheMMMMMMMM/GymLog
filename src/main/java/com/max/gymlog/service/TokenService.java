package com.max.gymlog.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory token registry for the single-instance learning application.
 * Replace with persistent, expiring sessions or signed tokens before production use.
 */
@Service
public class TokenService {
    private final Map<String, Long> tokens = new ConcurrentHashMap<>();

    public void save(String token, Long userId) {
        tokens.put(token, userId);
    }

    public Optional<Long> getUserId(String token) {
        return Optional.ofNullable(token == null ? null : tokens.get(token));
    }

    public void revoke(String token) {
        if (token != null) tokens.remove(token);
    }
}
