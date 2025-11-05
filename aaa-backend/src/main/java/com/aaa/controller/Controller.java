package com.aaa.controller;

import com.aaa.entity.Script;
import com.aaa.service.AiScriptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor // AiScriptService 주입을 위한 생성자 자동 생성
public class Controller {

    private final AiScriptService aiScriptService;

    @GetMapping("/api/hello")
    public String hello() {
        return "Hello from AI Acting Academy Backend!";
    }

    // DB 연결 없이 GMS API 키 작동 여부만 테스트하기 위한 엔드포인트
    @GetMapping("/api/test/generate-script")
    public ResponseEntity<String> testGenerateScript() {
        String result = aiScriptService.testGmsApiConnection();
        return ResponseEntity.ok(result);
    }
}
