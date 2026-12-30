package org.example.springai.service;

import org.example.springai.dto.SupportAnalysis;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class NoSDKService {

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final String model;

    public NoSDKService(
            JsonMapper jsonMapper,
            @Value("${GOOGLE_API_KEY}") String apiKey,
            @Value("${GEMINI_MODEL}") String model)
     {
        this.jsonMapper = jsonMapper;
        this.model = model;

        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/openai")
                .defaultHeader(
                        "Authorization",
                        "Bearer " + apiKey)
                .defaultHeader(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE)
                .build();}


    public SupportAnalysis analyzeMessage(String customerMessage) {

        Map<String, Object> schema = Map.of(
                "type", "object",
                "properties", Map.of(
                        "category", Map.of(
                                "type", "string",
                                "enum", List.of(
                                        "DELIVERY_ISSUE",
                                        "REFUND_REQUEST",
                                        "TECHNICAL_ISSUE",
                                        "PAYMENT_ISSUE",
                                        "OTHER"
                                )
                        ),
                        "sentiment", Map.of(
                                "type", "string",
                                "enum", List.of(
                                        "POSITIVE",
                                        "NEUTRAL",
                                        "NEGATIVE"
                                )
                        ),
                        "summary", Map.of(
                                "type", "string"
                        ),
                        "priority", Map.of(
                                "type", "string",
                                "enum", List.of(
                                        "LOW",
                                        "MEDIUM",
                                        "HIGH"
                                )
                        ),
                        "needsHuman", Map.of(
                                "type", "boolean"
                        ),
                        "reply", Map.of(
                                "type", "string"
                        )
                ),
                "required", List.of(
                        "category",
                        "sentiment",
                        "summary",
                        "priority",
                        "needsHuman",
                        "reply"
                ),
                "additionalProperties", false
        );

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", """
                                        You are a customer support assistant.
                                        Analyze the customer's message.
                                        Never invent order information.
                                        Return a suitable reply.
                                        """
                        ),
                        Map.of(
                                "role", "user",
                                "content", customerMessage)
                ),
                "temperature", 1,
                "max_completion_tokens", 2048,
                "top_p", 1,
                "reasoning_effort", "medium",
                "stream", false,
                "response_format", Map.of(
                        "type", "json_schema",
                        "json_schema", Map.of(
                                "name", "support_analysis",
                                "strict", true,
                                "schema", schema)
                )
        );

        JsonNode response = restClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(JsonNode.class);

        String outputText = extractOutputText(response);

        try {
            return jsonMapper.readValue(
                    outputText,
                    SupportAnalysis.class
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not parse AI response", e
            );
        }
    }

    private String extractOutputText(JsonNode response) {

        return response
                .path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

    }
}