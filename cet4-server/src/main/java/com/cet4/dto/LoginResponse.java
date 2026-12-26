package com.cet4.dto;

public record LoginResponse(
        String token,
        Long userId,
        String username,
        Integer dailyTarget
) {
}
