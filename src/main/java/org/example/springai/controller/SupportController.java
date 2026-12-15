package org.example.springai.controller;

import org.example.springai.dto.CustomerMessage;
import org.example.springai.dto.SupportAnalysis;
import org.example.springai.service.OpenAiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final OpenAiService openAiService;

    public SupportController(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    @PostMapping("/analyze")
    public SupportAnalysis analyze(
            @RequestBody CustomerMessage request
    ) {
        return openAiService.analyzeMessage(
                request.message()
        );
    }
}
