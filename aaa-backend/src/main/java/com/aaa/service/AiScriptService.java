package com.aaa.service;

import com.aaa.entity.Genre;
import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AiScriptService {

    private final RestTemplate restTemplate;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;

    @Value("${openai.api.key}")
    private String OPENAI_API_KEY;

    private static final String GMS_API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/chat/completions";
    private static final String GMS_MODEL = "gpt-4o-mini";

    public AiScriptService(ScriptRepository scriptRepository, UserRepository userRepository,
                           RestTemplateBuilder restTemplateBuilder) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
        this.restTemplate = restTemplateBuilder.build();
    }

    @PostConstruct
    public void checkKey() {
        if (OPENAI_API_KEY == null || OPENAI_API_KEY.isBlank())
            System.err.println("❌ GMS API Key missing! Check Jenkins or application.yml");
        else
            System.out.println("✅ GMS API Key detected: " + OPENAI_API_KEY.substring(0, 8) + "****");
    }

    // ✅ 테스트
    public String testGmsApiConnection() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + OPENAI_API_KEY);
            headers.set("Accept", "application/json");
            headers.set("Connection", "keep-alive");

            // ✅ GMS 공식 요구 포맷 (OpenAI chat-completions 완전 호환)
            Map<String, Object> body = Map.of(
                    "model", GMS_MODEL,
                    "messages", List.of(
                            Map.of("role", "system", "content", List.of(Map.of("type", "text", "text", "You are a helpful assistant."))),
                            Map.of("role", "user", "content", List.of(Map.of("type", "text", "text", "한국어로 '테스트 성공'이라고만 짧게 대답해줘.")))
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(GMS_API_URL, entity, String.class);

            System.out.println("✅ Response: " + response.getBody());
            return response.getBody();

        } catch (Exception e) {
            e.printStackTrace();
            return "GMS API 테스트 실패: " + e.getMessage();
        }
    }

    // ✅ 대본 생성
    public Script generateAiScript(Long userId, Genre genre, String situation, String emotion, int length) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        String prompt = String.format(
                "장르: %s\n상황: %s\n감정: %s\n길이: 약 %d자\n\n이 조건에 맞는 짧은 한국어 연극 대본을 작성해주세요.",
                genre.getNameKo(), situation, emotion, length
        );

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + OPENAI_API_KEY);
            headers.set("Accept", "application/json");

            Map<String, Object> body = Map.of(
                    "model", GMS_MODEL,
                    "messages", List.of(
                            Map.of("role", "system", "content", List.of(Map.of("type", "text", "text", "You are a helpful assistant."))),
                            Map.of("role", "user", "content", List.of(Map.of("type", "text", "text", prompt)))
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(GMS_API_URL, entity, Map.class);

            Map<String, Object> respBody = response.getBody();
            List<Map<String, Object>> choices = (List<Map<String, Object>>) respBody.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) message.get("content");

            Script script = new Script();
            script.setUser(user);
            script.setGenre(genre);
            script.setContent(content);

            String title = Arrays.stream(content.split("\n"))
                    .filter(line -> line.startsWith("제목:"))
                    .findFirst()
                    .map(line -> line.replace("제목:", "").trim())
                    .orElse("제목 없음");

            script.setTitle(title);
            return scriptRepository.save(script);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("AI 대본 생성 실패: " + e.getMessage());
        }
    }
}
