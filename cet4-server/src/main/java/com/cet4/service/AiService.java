package com.cet4.service;

import com.cet4.common.BizException;
import com.cet4.dto.ChatRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * AI 对话服务：转发到 OpenAI 兼容的 chat/completions 接口（默认阿里云千问）
 */
@Slf4j
@Service
public class AiService {

    private static final String SYSTEM_PROMPT = """
            你是「背了吗」英语单词学习 App 内置的学习助手，用户是中国大学生，正在备考 CET-4/CET-6。
            请遵循：
            1. 用简洁的中文回答，涉及单词时给出音标、词性、常见搭配和例句（例句附中文翻译）。
            2. 优先解释易混词辨析、词根词缀记忆法、真题常见考法。
            3. 与英语学习无关的问题，礼貌引导回学习话题。
            4. 回答控制在 300 字以内，重点突出，可用短列表。
            """;

    private static final int HISTORY_LIMIT = 10;
    private static final int CONTENT_MAX = 500;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${ai.base-url}")
    private String baseUrl;

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.model}")
    private String model;

    public String chat(String userMessage, List<ChatRequest.HistoryItem> history) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new BizException("AI 服务未配置：请设置环境变量 AI_API_KEY 后重启服务");
        }
        ObjectNode body = mapper.createObjectNode();
        body.put("model", model);
        body.put("max_tokens", 600);
        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM_PROMPT);
        appendHistory(messages, history);
        messages.addObject().put("role", "user").put("content", userMessage);

        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (resp.statusCode() != 200) {
                log.warn("AI 接口返回 {}: {}", resp.statusCode(), resp.body());
                throw new BizException("AI 服务返回错误(" + resp.statusCode() + ")，请检查 API Key 与模型名");
            }
            JsonNode node = mapper.readTree(resp.body());
            String reply = node.path("choices").path(0).path("message").path("content").asText("");
            return reply.isBlank() ? "（模型没有返回内容，请换个问题试试）" : reply;
        } catch (BizException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("AI 请求被中断");
        } catch (Exception e) {
            log.error("AI 调用异常", e);
            throw new BizException("AI 服务请求失败，请检查网络或稍后再试");
        }
    }

    private void appendHistory(ArrayNode messages, List<ChatRequest.HistoryItem> history) {
        if (history == null || history.isEmpty()) {
            return;
        }
        List<ChatRequest.HistoryItem> recent = history.size() > HISTORY_LIMIT
                ? history.subList(history.size() - HISTORY_LIMIT, history.size())
                : history;
        for (ChatRequest.HistoryItem item : recent) {
            boolean valid = item != null && item.content() != null && !item.content().isBlank()
                    && ("user".equals(item.role()) || "assistant".equals(item.role()));
            if (!valid) {
                continue;
            }
            String content = item.content().length() > CONTENT_MAX
                    ? item.content().substring(0, CONTENT_MAX)
                    : item.content();
            messages.addObject().put("role", item.role()).put("content", content);
        }
    }
}
