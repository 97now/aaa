package com.aaa.controller;

import com.aaa.entity.Script;
import com.aaa.dto.AiScriptRequest;
import com.aaa.service.AiScriptService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiScriptController {

    private final AiScriptService aiScriptService;

    public AiScriptController(AiScriptService aiScriptService) {
        this.aiScriptService = aiScriptService;
    }

    // AI 대본 생성
    @PostMapping("/generate")
    public Script generateScript(@RequestBody AiScriptRequest request) {
        return aiScriptService.generateAiScript(
                request.userId(),
                request.genre(),
                request.situation(),
                request.emotion(),
                request.length()
        );
    }
    @GetMapping("/test-gms")
    public String testGmsConnection() {
        return aiScriptService.testGmsApiConnection();
    }
}
