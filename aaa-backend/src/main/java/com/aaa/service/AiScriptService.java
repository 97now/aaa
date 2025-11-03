package com.aaa.service;

import com.aaa.entity.Genre;
import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.GenreRepository;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;

@Service
public class AiScriptService {

    private final RestTemplate restTemplate;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;
    private final GenreRepository genreRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ✅ SSAFY GMS 키 (환경변수 or application.yml)
    @Value("${openai.api.key}")
    private String OPENAI_API_KEY;

    // ✅ SSAFY GMS 서버 엔드포인트 (공식 문서 기준)
    private static final String GMS_API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/chat/completions";

    public AiScriptService(ScriptRepository scriptRepository, UserRepository userRepository, GenreRepository genreRepository) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
        this.genreRepository = genreRepository;

        // ✅ Apache HttpClient 기반 RestTemplate 생성 (Host 헤더 덮어쓰기 가능)
        HttpClient httpClient = HttpClients.custom().build();
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        this.restTemplate = new RestTemplate(factory);
    }

    @PostConstruct
    public void checkKey() {
        if (OPENAI_API_KEY != null && !OPENAI_API_KEY.isEmpty()) {
            System.out.println("✅ GMS API Key loaded successfully (first 8 chars): "
                    + OPENAI_API_KEY.substring(0, Math.min(8, OPENAI_API_KEY.length())) + "****");
        } else {
            System.err.println("❌ GMS API Key is missing! Check IntelliJ Run Config or application.yml");
        }
    }

    public Script generateAiScript(Long userId, Long genreId, String emotion, int characters, String length) {

        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new RuntimeException("해당 장르를 찾을 수 없습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        // ✅ 프롬프트 구성
        String prompt = String.format(
                "장르: %s (%s)\n감정: %s\n등장인물 수: %d명\n길이: %s\n" +
                        "이 조건에 맞는 짧은 한국어 연극 대본을 작성해 주세요.\n" +
                        "출력 형식: 제목 / 본문",
                genre.getNameKo(), genre.getNameEn(), emotion, characters, length
        );

        // ✅ GMS 요청 헤더 구성
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(OPENAI_API_KEY); // Authorization: Bearer <KEY>
        headers.set("Host", "api.openai.com"); // ✅ GMS 프록시 필수 헤더

        // ✅ 요청 바디 — OpenAI 표준 형식
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", "gpt-4o"); // ✅ GMS에서 지원되는 모델

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", "You are a helpful Korean playwright assistant."));
        messages.add(Map.of("role", "user", "content", prompt));
        body.put("messages", messages);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            // 디버깅 로그
            String requestBodyJson = objectMapper.writeValueAsString(body);
            System.out.println("📤 Request URL: " + GMS_API_URL);
            System.out.println("📤 Request Body: " + requestBodyJson);
            System.out.println("📤 Authorization Header: Bearer " +
                    (OPENAI_API_KEY != null && OPENAI_API_KEY.length() > 8
                            ? OPENAI_API_KEY.substring(0, 8) + "..."
                            : "NULL"));

            // ✅ GMS 호출
            String response = restTemplate.postForObject(GMS_API_URL, entity, String.class);
            System.out.println("✅ GMS raw response: " + response);

            // ✅ 응답 파싱
            String content = new JSONObject(response)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .optString("content", "AI 응답을 불러오지 못했습니다.");

            // ✅ Script 엔티티 저장
            Script script = new Script();
            script.setUser(user);
            script.setGenre(genre);

            // 제목과 내용 분리
            String[] parts = content.split("\n", 2);
            script.setTitle(parts[0].replace("제목:", "").trim());
            script.setContent(content);

            return scriptRepository.save(script);

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            System.err.println("❌ HTTP Client Error:");
            System.err.println("Status Code: " + e.getStatusCode());
            System.err.println("Response Body: " + e.getResponseBodyAsString());
            System.err.println("Request Body: " + (entity.getBody() != null ? entity.getBody().toString() : "null"));
            e.printStackTrace();
            throw new RuntimeException("❌ AI 대본 생성 중 오류 발생 (HTTP " + e.getStatusCode() + "): " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ 예상치 못한 오류 발생:");
            System.err.println("Error Type: " + e.getClass().getName());
            System.err.println("Error Message: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("❌ AI 대본 생성 중 오류 발생: " + e.getMessage(), e);
        }
    }
}
