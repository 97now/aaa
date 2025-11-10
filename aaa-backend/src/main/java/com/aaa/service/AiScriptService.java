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
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AiScriptService {

    private final RestTemplate restTemplate;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Value("${openai.api.key}")
    private String OPENAI_API_KEY;

    // ✅ GMS Chat Completions 엔드포인트 사용
    private static final String GMS_API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/responses";
    private static final String GMS_MODEL = "gpt-4o"; // ✅ GMS가 지원하는 최신 모델


    public AiScriptService(ScriptRepository scriptRepository, UserRepository userRepository,
                           RestTemplateBuilder restTemplateBuilder, ObjectMapper objectMapper) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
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

    // ✅ GMS 연결 테스트
    public String testGmsApiConnection() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(OPENAI_API_KEY); // 예: S13P32A403-... 키

        Map<String, Object> requestBody = Map.of(
                "model", "gpt-4o-mini",
                "input", "한국어로 '테스트 성공'이라고만 짧게 대답해줘."
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("📤 [API-ONLY-TEST] GMS Responses 엔드포인트 테스트 시작...");
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "https://gms.ssafy.io/gmsapi/api.openai.com/v1/responses",
                    entity,
                    String.class
            );

            System.out.println("✅ [GMS] 응답 수신 완료:");
            System.out.println(response.getBody());
            return response.getBody();

        } catch (Exception e) {
            System.err.println("❌ [GMS ERROR] API 테스트 실패:");
            e.printStackTrace();
            return "GMS API 테스트 실패: " + e.getMessage();
        }
    }



    /**
     * AI 대본 생성용 메서드
     */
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
        headers.set("Host", "api.openai.com");

        // ✅ ChatGPT 규격 messages 배열
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        GmsApiRequest requestBody = new GmsApiRequest(GMS_MODEL, List.of(message));
        HttpEntity<GmsApiRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("📤 [SCRIPT] GMS 대본 생성 요청 시작...");
            GmsApiResponse response = restTemplate.postForObject(GMS_API_URL, entity, GmsApiResponse.class);
            System.out.println("✅ [SCRIPT] GMS 응답 수신 완료: " + response);

            if (response == null || response.choices() == null || response.choices().length == 0)
                throw new RuntimeException("AI 응답이 비어 있습니다.");

            String content = response.choices()[0].message().content();
            if (content.isBlank()) content = "AI 응답을 불러오지 못했습니다.";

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

    // --- DTO ---
    private record GmsApiRequest(String model, List<Map<String, String>> messages) {}
    private record GmsApiResponse(Choice[] choices) {}
    private record Choice(Message message) {}
    private record Message(String role, String content) {}
}
