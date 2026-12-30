package org.example.springai.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import org.example.springai.dto.SupportAnalysis;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

@Service
public class SDKService {
    private final JsonMapper jsonMapper;
    private final String model;
    private final Client client;


    public SDKService(
            JsonMapper jsonMapper,
            @Value("${GEMINI_MODEL}") String model,
            @Value("${GOOGLE_API_KEY}") String apiKey
    ) {
        this.jsonMapper = jsonMapper;
        this.model = model;

        System.out.println("HTTP_PROXY = " + System.getenv("HTTP_PROXY"));
        System.out.println("HTTPS_PROXY = " + System.getenv("HTTPS_PROXY"));

        System.out.println("HTTPS Proxy Host = " +
                System.getProperty("https.proxyHost"));

        System.out.println("HTTPS Proxy Port = " +
                System.getProperty("https.proxyPort"));

        this.client = Client.builder()
                .vertexAI(false)
                .apiKey(apiKey)
                .build();
    }

    private final Map<String, Object> schema = Map.of(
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

    public SupportAnalysis analyzeMessage(String customerMessage) {

        String prompt = """
                    You are a professional customer support assistant.
                
                Analyze the customer's message and return the following information:
                
                1. category: Classify the customer's issue.
                2. sentiment: Identify the customer's emotional tone.
                3. summary: Provide a concise summary of the message.
                4. priority: Determine the urgency of the issue.
                5. needsHuman: Determine whether human support is required.
                6. reply: Write a professional and helpful response to the customer.
                
                Important rules:
                - Never invent order information or customer details.
                - If the customer explicitly requests a refund, use REFUND_REQUEST.
                - If the issue concerns delivery, use DELIVERY_ISSUE.
                - If the issue concerns a technical problem, use TECHNICAL_ISSUE.
                - If the issue concerns payment, use PAYMENT_ISSUE.
                - Use OTHER when no category matches.
                - Escalate serious or unresolved issues to human support.
                - Keep the reply polite, clear, and professional.
                
                Customer message:
                %s
                """.formatted(customerMessage);

        GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .responseJsonSchema(schema)
                .build();

        GenerateContentResponse response = client.models.generateContent(
                model,
                prompt,
                config
        );

        if (response == null) {
            throw new IllegalStateException("Gemini returned an empty response");
        }

        SupportAnalysis supportAnalysis =
                jsonMapper.readValue(
                        response.text(),
                        SupportAnalysis.class
                );

        return supportAnalysis;
    }
}
