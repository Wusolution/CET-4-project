package com.cet4.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(

        @NotBlank(message = "消息不能为空")
        @Size(max = 1000, message = "消息过长")
        String message,

        /** 最近的历史消息（role: user/assistant），由客户端携带，服务端截断使用 */
        List<HistoryItem> history
) {
    public record HistoryItem(String role, String content) {
    }
}
