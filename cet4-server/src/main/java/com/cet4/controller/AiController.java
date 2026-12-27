package com.cet4.controller;

import com.cet4.common.Result;
import com.cet4.dto.ChatRequest;
import com.cet4.service.AiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    /** AI 问答：{ message, history? } -> { reply } */
    @PostMapping("/chat")
    public Result<Map<String, String>> chat(@Valid @RequestBody ChatRequest req) {
        return Result.ok(Map.of("reply", aiService.chat(req.message(), req.history())));
    }
}
