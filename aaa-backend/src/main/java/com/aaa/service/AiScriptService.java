package com.aaa.service;

import com.aaa.entity.Genre;
import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiScriptService {

    private final RestTemplate restTemplate;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Value("${openai.api.key}")
    private String OPENAI_API_KEY;

    // ✅ SSAFY GMS Chat Completions 엔드포인트
    private static final String GMS_API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/chat/completions";
    private static final String GMS_MODEL = "gpt-4o-mini";

    public AiScriptService(ScriptRepository scriptRepository, UserRepository userRepository,
                           ObjectMapper objectMapper) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;

        // ✅ Cloudflare 및 TLS1.3 완전 호환 HttpClient 설정
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(10))
                .setResponseTimeout(Timeout.ofSeconds(20))
                .build();

        HttpClient httpClient = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        this.restTemplate = new RestTemplate(factory);
    }

    @PostConstruct
    public void checkKey() {
        if (OPENAI_API_KEY != null && !OPENAI_API_KEY.isEmpty()) {
            System.out.println("✅ GMS API Key loaded successfully (first 8 chars): "
                    + OPENAI_API_KEY.substring(0, Math.min(8, OPENAI_API_KEY.length())) + "****");
        } else {
            System.err.println("❌ GMS API Key is missing! Check Jenkins or application.yml");
        }
    }

    // ✅ SSAFY GMS 연결 테스트
    public String testGmsApiConnection() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(OPENAI_API_KEY);
        headers.set("User-Agent", "python-requests/2.31.0");
        headers.set("Accept", "application/json");
        headers.set("Connection", "keep-alive");

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", GMS_MODEL);
        requestBody.put("messages", List.of(
                Map.of("role", "developer", "content", "You are a helpful assistant."),
                Map.of("role", "user", "content", "한국어로 '테스트 성공'이라고만 짧게 대답해줘.")
        ));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("📤 [GMS TEST] SSAFY GMS Chat Completions 요청 중...");
            ResponseEntity<String> response = restTemplate.postForEntity(GMS_API_URL, entity, String.class);
            System.out.println("✅ [GMS 응답 수신]");
            System.out.println("Status: " + response.getStatusCode());
            System.out.println("Body: " + response.getBody());
            return response.getBody();
        } catch (Exception e) {
            System.err.println("❌ [GMS ERROR] API 호출 실패:");
            e.printStackTrace();
            return "GMS API 테스트 실패: " + e.getMessage();
        }
    }

    // ✅ AI 대본 생성
    public Script generateAiScript(Long userId, Genre genre, String situation, String emotion, int length) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        String prompt = String.format(
                "장르: %s\n상황: %s\n분위기: %s\n글자 수: %d자 내외\n\n" +
                        "이 조건에 맞는 짧은 한국어 연극 대본을 작성해 주세요.\n" +
                        "출력 형식은 첫 줄에 '제목: <당신이 지은 제목>' 형식으로 제목을 먼저 쓰고, 그 다음 줄부터 대본 본문을 작성해주세요.",
                genre.getNameKo(), situation, emotion, length
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(OPENAI_API_KEY);
        headers.set("User-Agent", "python-requests/2.31.0");
        headers.set("Accept", "application/json");

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", GMS_MODEL);
        requestBody.put("messages", List.of(
                Map.of("role", "developer", "content", "You are a helpful assistant."),
                Map.of("role", "user", "content", prompt)
        ));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("📤 [SCRIPT] GMS 대본 생성 요청 시작...");
            ResponseEntity<Map> response = restTemplate.postForEntity(GMS_API_URL, entity, Map.class);
            System.out.println("✅ [SCRIPT] GMS 응답 수신 완료");
            Map body = response.getBody();

            List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
            if (choices == null || choices.isEmpty())
                throw new RuntimeException("AI 응답이 비어 있습니다.");

            Map<String, Object> messageData = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) messageData.get("content");
            if (content == null || content.isBlank())
                content = "AI 응답을 불러오지 못했습니다.";

            Script script = new Script();
            script.setUser(user);
            script.setGenre(genre);

            String[] lines = content.split("\n");
            String title = Arrays.stream(lines)
                    .filter(line -> line.startsWith("제목:"))
                    .findFirst()
                    .map(line -> line.replace("제목:", "").trim())
                    .orElse("제목 없음");

            script.setTitle(title);
            script.setContent(content);

            return scriptRepository.save(script);

        } catch (Exception e) {
            System.err.println("❌ [SCRIPT ERROR] GMS 요청 중 오류 발생:");
            e.printStackTrace();
            throw new RuntimeException("AI 대본 생성 실패: " + e.getMessage());
        }
    }
}
