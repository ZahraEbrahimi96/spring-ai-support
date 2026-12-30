package org.example.springai.dto;

public record SupportAnalysis(
        String category,
        String sentiment,
        String summary,
        String priority,
        boolean needsHuman,
        String reply
) {
}
