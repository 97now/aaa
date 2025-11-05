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
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AiScriptService {

    private final RestTemplate restTemplate;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    // ✅ SSAFY GMS 키 (환경변수 or application.yml)
    @Value("${openai.api.key}")
    private String OPENAI_API_KEY;

    // ✅ SSAFY GMS 서버 엔드포인트 (공식 문서 기준)
    private static final String GMS_API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/responses";
    private static final String GMS_MODEL = "gpt-4.1"; // GMS에서 사용하는 모델명 상수화

    public AiScriptService(ScriptRepository scriptRepository, UserRepository userRepository, RestTemplateBuilder restTemplateBuilder, ObjectMapper objectMapper) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;

        // ✅ GMS 프록시가 요구하는 'Host' 헤더를 직접 설정하기 위해 SimpleClientHttpRequestFactory를 사용합니다.
        // HttpComponentsClientHttpRequestFactory는 Host 헤더 변경을 허용하지 않습니다.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setBufferRequestBody(false); // POST 요청 시 스트리밍을 위해 필요

        this.restTemplate = restTemplateBuilder.requestFactory(() -> requestFactory).build();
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

    public Script generateAiScript(Long userId, Genre genre, String situation, String emotion, int length) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        // ✅ 프롬프트 구성
        String prompt = String.format(
                "장르: %s\n상황: %s\n분위기: %s\n글자 수: %d자 내외\n\n" +
                        "이 조건에 맞는 짧은 한국어 연극 대본을 작성해 주세요.\n" +
                        "출력 형식은 첫 줄에 '제목: <당신이 지은 제목>' 형식으로 제목을 먼저 쓰고, 그 다음 줄부터 대본 본문을 작성해주세요.",
                genre.getNameKo(), situation, emotion, length
        );

        // ✅ GMS 요청 헤더 구성
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(OPENAI_API_KEY); // Authorization: Bearer <KEY>
        headers.set("Host", "api.openai.com"); // ✅ GMS 프록시 필수 헤더: 이 요청이 OpenAI로 가야 함을 명시

        // ✅ DTO를 사용하여 타입-세이프한 요청 바디 생성
        GmsApiRequest requestBody = new GmsApiRequest(GMS_MODEL, prompt);

        HttpEntity<GmsApiRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            // 디버깅 로그
            String requestBodyJson = objectMapper.writeValueAsString(requestBody);
            System.out.println("📤 Request URL: " + GMS_API_URL);
            System.out.println("📤 Request Body: " + requestBodyJson);
            System.out.println("📤 Authorization Header: Bearer " +
                    (OPENAI_API_KEY != null && OPENAI_API_KEY.length() > 8
                            ? OPENAI_API_KEY.substring(0, 8) + "..."
                            : "NULL"));

            // ✅ GMS 호출
            GmsApiResponse response = restTemplate.postForObject(GMS_API_URL, entity, GmsApiResponse.class);
            System.out.println("✅ GMS parsed response: " + response);

            // ✅ 응답 파싱
            if (response == null || response.output() == null) {
                throw new RuntimeException("AI로부터 유효한 응답을 받지 못했습니다.");
            }
            String content = response.output();
            if (content.isBlank()) {
                content = "AI 응답을 불러오지 못했습니다.";
            }

            // ✅ Script 엔티티 저장
            Script script = new Script();
            script.setUser(user);
            script.setGenre(genre);

            // ✅ AI 응답이 불안정할 수 있으므로, 더 안전하게 제목과 본문을 분리합니다.
            String[] lines = content.split("\n");
            String title = Arrays.stream(lines)
                                 .filter(line -> line.startsWith("제목:"))
                                 .findFirst()
                                 .map(line -> line.replace("제목:", "").trim())
                                 .orElse("제목 없음");
            script.setTitle(title);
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

    /**
     * DB를 거치지 않고 GMS API 연결 및 키 작동 여부만 순수하게 테스트하는 메소드.
     * @return AI가 생성한 원본 텍스트
     */
    public String testGmsApiConnection() {
        String testPrompt = "한국어로 '테스트 성공'이라고만 짧게 대답해줘.";

        // ✅ GMS 요청 헤더 구성
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(OPENAI_API_KEY); // Authorization: Bearer <KEY>
        headers.set("Host", "api.openai.com"); // ✅ GMS 프록시 필수 헤더: 이 요청이 OpenAI로 가야 함을 명시

        // ✅ DTO를 사용하여 타입-세이프한 요청 바디 생성
        GmsApiRequest requestBody = new GmsApiRequest(GMS_MODEL, testPrompt);

        HttpEntity<GmsApiRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("📤 [API-ONLY-TEST] GMS API 연결 테스트를 시작합니다...");

            // ✅ GMS 호출
            GmsApiResponse response = restTemplate.postForObject(GMS_API_URL, entity, GmsApiResponse.class);
            System.out.println("✅ [API-ONLY-TEST] GMS로부터 응답을 받았습니다: " + response);

            // ✅ 응답 파싱
            if (response == null || response.output() == null) {
                throw new RuntimeException("AI로부터 유효한 응답을 받지 못했습니다.");
            }
            return response.output();

        } catch (Exception e) {
            System.err.println("❌ [API-ONLY-TEST] GMS API 테스트 중 오류 발생:");
            e.printStackTrace();
            return "GMS API 테스트에 실패했습니다. 백엔드 콘솔 로그를 확인해주세요. 오류: " + e.getMessage();
        }
    }

    // --- DTO Classes for OpenAI API ---
    // record를 사용하면 불변 데이터를 간결하게 표현할 수 있습니다. (Java 17+)
    private record GmsApiRequest(String model, String input) {}

    // GMS API의 응답 형식에 맞춘 DTO
    private record GmsApiResponse(String output) {}
}
