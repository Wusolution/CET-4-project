package com.cet4.dto;

/**
 * 学习进度统计
 */
public record StatsVO(
        long totalWords,
        long studied,
        long today,
        long due,
        long favorites,
        int progress,
        int dailyTarget
) {
}
