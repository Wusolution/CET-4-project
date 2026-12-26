package com.cet4.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存 Token 管理：登录后签发，7 天有效。
 * 服务重启后需要重新登录（个人学习项目足够；要持久化可换 JWT + Redis）
 */
@Service
public class TokenService {

    private record Entry(Long userId, LocalDateTime expireAt) {
    }

    private static final int DAYS = 7;

    private final Map<String, Entry> tokens = new ConcurrentHashMap<>();

    public String create(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokens.put(token, new Entry(userId, LocalDateTime.now().plusDays(DAYS)));
        return token;
    }

    public Long resolve(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Entry entry = tokens.get(token);
        if (entry == null) {
            return null;
        }
        if (entry.expireAt().isBefore(LocalDateTime.now())) {
            tokens.remove(token);
            return null;
        }
        return entry.userId();
    }

    public void remove(String token) {
        if (token != null) {
            tokens.remove(token);
        }
    }
}
