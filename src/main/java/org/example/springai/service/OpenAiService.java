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
public class OpenAiService {

    private final RestClient restClient;
    private final JsonMapper objectMapper;
    private final String model;

    public OpenAiService(
            JsonMapper objectMapper,
            @Value("${groq.api-key}") String apiKey,
            @Value("${groq.model}") String model)
     {
        this.objectMapper = objectMapper;
        this.model = model;

        this.restClient = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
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
                        "needs_human", Map.of(
                                "type", "boolean"
                        ),
                        "reply", Map.of(
                                "type", "string"
                        )
                ),
                "required", List.of(
                        "category",
                        "sentiment",
                        "needs_human",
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
            return objectMapper.readValue(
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