package com.cet4.dto;

import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(
        @NotNull(message = "缺少单词id")
        Long wordId,

        @NotNull(message = "缺少收藏状态")
        Boolean favorite
) {
}
