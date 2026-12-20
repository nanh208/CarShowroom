package com.ares.shop.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Optional image description used to turn uploaded photos into catalog search terms. */
@Service
public class AiService {
    private final ObjectMapper om = new ObjectMapper().findAndRegisterModules();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final String key;
    private final String base;
    private final String model;
    private final int timeoutS;

    public AiService(@Value("${app.ai.api-key:}") String key,
                     @Value("${app.ai.base-url:https://api.openai.com/v1}") String base,
                     @Value("${app.ai.model:gpt-4o-mini}") String model,
                     @Value("${app.ai.timeout-seconds:25}") int timeoutS) {
        this.key = key.trim();
        this.base = base.replaceAll("/+$", "");
        this.model = model;
        this.timeoutS = timeoutS;
    }

    public boolean enabled() { return !key.isEmpty(); }

    public String describeImage(byte[] image, String mime) throws Exception {
        String data = "data:" + (mime == null ? "image/jpeg" : mime) + ";base64," + Base64.getEncoder().encodeToString(image);
        Map<String, Object> body = Map.of("model", model, "max_tokens", 40, "temperature", 0, "messages", List.of(Map.of("role", "user", "content", List.of(
            Map.of("type", "text", "text", "Ảnh này là xe mô hình/đồ chơi gì? Trả về 3-6 từ khoá tìm kiếm (hãng xe, mẫu xe, loại: xe RC/mô hình/lego, màu), cách nhau bởi dấu cách, không giải thích."),
            Map.of("type", "image_url", "image_url", Map.of("url", data))))));
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/chat/completions"))
            .timeout(Duration.ofSeconds(timeoutS))
            .header("Authorization", "Bearer " + key)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(om.writeValueAsString(body)))
            .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) return null;
        Map<?, ?> payload = om.readValue(response.body(), Map.class);
        List<?> choices = (List<?>) payload.get("choices");
        if (choices == null || choices.isEmpty()) return null;
        Map<?, ?> choice = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) choice.get("message");
        return Objects.toString(message.get("content"), "").replaceAll("[\\r\\n,]+", " ").trim();
    }
}
