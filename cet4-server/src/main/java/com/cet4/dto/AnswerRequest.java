package com.cet4.dto;

import jakarta.validation.constraints.NotNull;

public record AnswerRequest(
        @NotNull(message = "缺少单词id")
        Long wordId,

        @NotNull(message = "缺少作答结果")
        Boolean recognized
) {
}
