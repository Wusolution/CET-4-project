package com.cet4.dto;

import java.util.List;

/**
 * 今日学习计划：先复习，后学新词
 */
public record PlanVO(
        List<WordVO> reviewWords,
        List<WordVO> newWords
) {
    public int total() {
        return reviewWords.size() + newWords.size();
    }
}
