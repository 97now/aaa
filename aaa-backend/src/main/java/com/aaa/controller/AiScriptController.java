package com.aaa.controller;

import com.aaa.entity.Script;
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
    public Script generateScript(
            @RequestParam Long userId,
            @RequestParam Long genreId,
            @RequestParam String emotion,
            @RequestParam int characters,
            @RequestParam String length
    ) {
        return aiScriptService.generateAiScript(userId, genreId, emotion, characters, length);
    }
}
