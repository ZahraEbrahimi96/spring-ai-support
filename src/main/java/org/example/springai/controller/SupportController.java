package org.example.springai.controller;

import org.example.springai.dto.CustomerMessage;
import org.example.springai.dto.SupportAnalysis;
import org.example.springai.service.NoSDKService;
import org.example.springai.service.SDKService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final NoSDKService noSDKService;
    private final SDKService sdkService;

    public SupportController(NoSDKService noSDKService, SDKService sdkService) {
        this.noSDKService = noSDKService;
        this.sdkService = sdkService;
    }

    @PostMapping("/analyze")
    public SupportAnalysis analyze(
            @RequestBody CustomerMessage request
    ) {
        return noSDKService.analyzeMessage(
                request.message()
        );
    }

    @PostMapping("/gemini")
    public SupportAnalysis withGemini(
            @RequestBody CustomerMessage request
    ) {
        return sdkService.analyzeMessage(
                request.message()
        );
    }
}
