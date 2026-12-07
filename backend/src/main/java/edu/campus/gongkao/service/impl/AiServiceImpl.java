package edu.campus.gongkao.service.impl;

import edu.campus.gongkao.dto.ChatRequest;
import edu.campus.gongkao.service.AiService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.*;

@Service
public class AiServiceImpl implements AiService {
    private final String baseUrl, apiKey, model;
    private final RestClient client;

    public AiServiceImpl(
            @Value("${app.ai.base-url:}") String baseUrl,
            @Value("${app.ai.api-key:}") String apiKey,
            @Value("${app.ai.model:}") String model,
            @Value("${app.ai.timeout-seconds:30}") int timeout) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.model = model;
        var http =
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(Math.max(1, timeout)))
                        .build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(Math.max(1, timeout)));
        client =
                RestClient.builder()
                        .requestFactory(factory)
                        .baseUrl(baseUrl.isBlank() ? "http://localhost" : baseUrl)
                        .defaultHeaders(
                                h -> {
                                    if (!apiKey.isBlank()) h.setBearerAuth(apiKey);
                                })
                        .build();
    }

    @Override
    public String chat(ChatRequest r) {
        if (baseUrl.isBlank() || apiKey.isBlank() || model.isBlank())
            throw new IllegalStateException("AI 问答服务尚未配置，请设置 AI_BASE_URL、AI_API_KEY 和 AI_MODEL");
        if (r.message() == null || r.message().isBlank())
            throw new IllegalArgumentException("请输入问题");
        try {
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(
                    Map.of(
                            "role",
                            "system",
                            "content",
                            "你是高校公务员考试备考助手。回答应准确、简洁，优先帮助理解行测、申论与备考规划。"));
            if (r.history() != null)
                r.history().stream()
                        .limit(10)
                        .forEach(
                                m ->
                                        messages.add(
                                                Map.of(
                                                        "role",
                                                        "assistant".equals(m.role())
                                                                ? "assistant"
                                                                : "user",
                                                        "content",
                                                        Objects.toString(m.content(), ""))));
            messages.add(Map.of("role", "user", "content", r.message()));
            Map<?, ?> response =
                    client.post()
                            .uri("/chat/completions")
                            .body(Map.of("model", model, "messages", messages, "temperature", 0.4))
                            .retrieve()
                            .body(Map.class);
            List<?> choices = (List<?>) response.get("choices");
            Map<?, ?> choice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) choice.get("message");
            return String.valueOf(message.get("content"));
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("AI 服务暂时无法响应，请稍后再试");
        }
    }
}
