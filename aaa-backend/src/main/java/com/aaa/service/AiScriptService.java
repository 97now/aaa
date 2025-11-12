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

    // ✅ Python GMS Proxy 서버 주소 (필요 시 IP 수정)
    private static final String PYTHON_PROXY_URL = "http://127.0.0.1:8000/generate";

    public AiScriptService(ScriptRepository scriptRepository, UserRepository userRepository) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(10))
                .setResponseTimeout(Timeout.ofSeconds(30))
                .build();

        HttpClient httpClient = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig)
                .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        this.restTemplate = new RestTemplate(factory);
    }

    @PostConstruct
    public void init() {
        System.out.println("✅ AiScriptService initialized — using Python Proxy: " + PYTHON_PROXY_URL);
    }

    // ✅ Python 프록시 테스트용 엔드포인트
    public String testGmsApiConnection() {
        String testPrompt = "한국어로 '테스트 성공'이라고만 말해줘.";
        return sendPromptToPython(testPrompt);
    }

    // ✅ Python 서버로 프롬프트 전송
    private String sendPromptToPython(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of("prompt", prompt);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(PYTHON_PROXY_URL, entity, Map.class);
            Map<String, Object> responseBody = response.getBody();

            if (responseBody == null)
                throw new RuntimeException("Python Proxy 응답이 비어 있습니다.");

            if (responseBody.containsKey("error"))
                throw new RuntimeException("Python Proxy 오류: " + responseBody.get("error"));

            return (String) responseBody.get("result");

        } catch (Exception e) {
            System.err.println("❌ [Python Proxy ERROR] 요청 실패:");
            e.printStackTrace();
            return "Python Proxy 요청 실패: " + e.getMessage();
        }
    }

    // ✅ 실제 AI 대본 생성
    public Script generateAiScript(Long userId, Genre genre, String situation, String emotion, int length) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        String prompt = String.format(
                "장르: %s\n상황: %s\n분위기: %s\n글자 수: %d자 내외\n\n" +
                        "이 조건에 맞는 짧은 한국어 연극 대본을 작성해 주세요.\n" +
                        "출력 형식은 첫 줄에 '제목: <당신이 지은 제목>' 형식으로 제목을 먼저 쓰고, 그 다음 줄부터 대본 본문을 작성해주세요.",
                genre.getNameKo(), situation, emotion, length
        );

        String content = sendPromptToPython(prompt);
        if (content == null || content.isBlank())
            throw new RuntimeException("AI 응답이 비어 있습니다.");

        Script script = new Script();
        script.setUser(user);
        script.setGenre(genre);

        // 제목 추출
        String[] lines = content.split("\n");
        String title = Arrays.stream(lines)
                .filter(line -> line.startsWith("제목:"))
                .findFirst()
                .map(line -> line.replace("제목:", "").trim())
                .orElse("제목 없음");

        script.setTitle(title);
        script.setContent(content);

        return scriptRepository.save(script);
    }
}
