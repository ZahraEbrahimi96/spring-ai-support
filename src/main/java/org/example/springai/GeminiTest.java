package org.example.springai;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import org.example.springai.dto.SupportAnalysis;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;


public class GeminiTest {
    public static void main(String[] args) throws NoSuchAlgorithmException, IOException, InterruptedException {


        String apiKey = System.getenv("GOOGLE_API_KEY");
        String model = System.getenv("GEMINI_MODEL");


        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GOOGLE_API_KEY is missing!"
            );
        }

        if (model == null || model.isBlank()) {
            throw new IllegalStateException(
                    "GEMINI_MODEL is missing!"
            );
        }

        Client client = Client.builder()
                .apiKey(apiKey)
                .vertexAI(false)
                .build();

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


        GenerateContentConfig config = GenerateContentConfig
                .builder()
                .responseMimeType("application/json")
                .responseJsonSchema(schema)
                .build();

        String customerMessage = """
                        I placed my order 10 days ago, but it still hasn't arrived.
                        I contacted support twice and nobody answered me.
                """;

        GenerateContentResponse response = client.models.generateContent(
                model,
                """
                        Analyze the following customer message.
                        Determine its category, priority, sentiment,
                        summary, and whether human support is needed.

                        Customer message:
                        """ + customerMessage,
                config

        );

//        System.out.println(response.text());

        JsonMapper mapper = new JsonMapper();

        SupportAnalysis analysis =
                mapper.readValue(
                        response.text(),
                        SupportAnalysis.class
                );

        System.out.println(analysis.category());


    }

}





