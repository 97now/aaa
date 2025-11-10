package com.aaa.controller;

import com.aaa.entity.Script;
import com.aaa.entity.Genre;
import com.aaa.dto.AiScriptRequest;
import com.aaa.service.AiScriptService;
import com.aaa.repository.GenreRepository;   // ✅ 장르 조회를 위해 추가
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiScriptController {

    private final AiScriptService aiScriptService;
    private final GenreRepository genreRepository;   // ✅ 추가

    public AiScriptController(AiScriptService aiScriptService, GenreRepository genreRepository) {
        this.aiScriptService = aiScriptService;
        this.genreRepository = genreRepository;
    }

    // AI 대본 생성
    @PostMapping("/generate")
    public Script generateScript(@RequestBody AiScriptRequest request) {
        // ✅ DB에서 Genre 엔티티 조회
        Genre genre = genreRepository.findByNameEnIgnoreCase(request.genre())
                .orElseThrow(() -> new IllegalArgumentException("유효하지 않은 장르입니다: " + request.genre()));

        return aiScriptService.generateAiScript(
                request.userId(),
                genre,
                request.situation(),
                request.emotion(),
                request.length()
        );
    }

    // GMS 연결 테스트
    @GetMapping("/test-gms")
    public String testGmsConnection() {
        return aiScriptService.testGmsApiConnection();
    }
}
