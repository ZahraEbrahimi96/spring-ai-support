package org.example.springai.dto;

public record SupportAnalysis(
        String category,
        String sentiment,
        boolean needs_human,
        String reply
) {
}
