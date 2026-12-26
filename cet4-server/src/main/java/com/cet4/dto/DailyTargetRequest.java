package com.cet4.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DailyTargetRequest(
        @NotNull(message = "缺少每日目标")
        @Min(value = 5, message = "每日新词最少 5 个")
        @Max(value = 100, message = "每日新词最多 100 个")
        Integer target
) {
}
