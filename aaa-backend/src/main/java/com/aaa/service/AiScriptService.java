package com.aaa.service;

import com.aaa.entity.Genre;
import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.util.Timeout;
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

    // ✅ Python GMS Proxy 서버 주소
    private static final String PYTHON_PROXY_URL = "http://gms-proxy:8000/generate";

    // ✅ 프롬프트 템플릿 (Ver.10 / Final)
    private static final String FINAL_PROMPT = """
            당신은 아리스토텔레스의 3막 구조부터 헐리우드 시나리오 작법까지, 
            모든 스토리텔링 이론에 통달한 현직 드라마 작가입니다.

            당신의 임무는 아래의 [핵심 조건]을 바탕으로, 
            '과거의 한 사건'을 뼈대로 삼아 '기-승-전-결'이 완벽하게 함축된 
            '짧은 연극 대본'을 창작하는 것입니다.

            ---[핵심 조건]---
            1. 장르: %s
            2. 상황 (Situation): %s
            3. 핵심 분위기 (Emotion): %s
            4. 글자 수: %d자 내외
            ------------------

            [창작 지침]

            1. [!!! 스토리 규칙 1: 핵심 과거 사건 정의 (The Anchor Fact)] (가장 중요)
               * 대본을 쓰기 전, 두 인물을 묶는 '구체적인 과거의 한 사건'을 (출력하지 말고) 머릿속으로 먼저 정의해야 합니다.
               * (나쁜 예): '그날', '그 사건' (X)
               * (좋은 예): '5년 전, 민수가 태호의 배신으로 억울하게 감옥에 감', '1년 전, 태호가 민수의 동생을 구하려다 실패함' (O)
               * 이 '사건'이 이 씬의 모든 대사와 갈등의 '중심 뼈대'가 됩니다.

            2. [!!! 스토리 규칙 2: 기-승-전-결 (3막 구조)] (중요)
               * 이 씬은 반드시 '설정-갈등 심화-절정-해결'의 4단계 구조를 압축하여 포함해야 합니다.
               * 1. 기 (설정): 두 인물이 [핵심 과거 사건]과 관련된 장소에서 만납니다.
               * 2. 승 (갈등 심화): 두 인물의 '목표'가 충돌합니다. (예: 한 명은 '사건'을 묻으려 하고, 한 명은 '사건'을 파헤치려 함)
               * 3. 전 (절정): 갈등이 최고조에 달하며, [규칙 1]의 '핵심 과거 사건'에 대한 '구체적인 진실'이 대사를 통해 드러나야 합니다.
                 ('그날' 같은 모호한 단어 사용 금지)
               * 4. 결 (해결): '진실'이 밝혀진 후, 두 인물의 관계가 '새로운 국면'으로 바뀐 채 씬이 끝납니다.

            3. [!!! 맥락 및 인물 설정 (규칙 1과 연동)] (중요)
               * (맥락 설정): '상황 묘사'는 [규칙 1]의 '핵심 과거 사건'이 일어났던 장소이거나, 그 사건을 상기시키는 장소여야 합니다.
                 배우가 몰입할 수 있도록 구체적으로 묘사하세요.
               * (인물 설정): 등장인물 설명(괄호 안)은 [규칙 1]의 '핵심 과거 사건'과 직접적으로 연결된 '구체적인 사실(Fact)'을 포함해야 합니다.
                 (예: '5년 전 그 사건의 유일한 목격자')
               * (논리 검증): 설정(예: 복싱)과 대사(예: 유도장)가 절대 모순되지 않도록 논리적으로 검증해야 합니다.

            4. [!!! 대화 규칙 1: '목표' 및 '설명 금지'] (매우 중요)
               * 캐릭터가 시인처럼 '묘사'하거나(`피 냄새가 난다`), 자신의 감정/주제를 '설명'하지 않도록 합니다. (`나는 죽은 놈이었어`)
               * 대신, '행동(지문)'이나 '목표가 있는 질문'으로 반응하세요.
               * (엄격 금지 예시): '그날' (X), '그때' (X), '그 사건' (X), '말해' (O, 단, 무엇을 말해야 하는지 구체적으로)

            5. [!!! 대화 규칙 2: B급 클리셰 금지] (매우 중요)
               * `쳐라. 쳐도 돼` (X), `이번엔 끝내자` (X), `미안하다는 말 안 한다` (X), `룰 없어` (X)
                 등 성의 없고 폼만 잡는 B급 영화 대사 사용을 엄격히 금지합니다.
               * 대신, 그 상황에서 실제 인간이 할 법한 망설임, 침묵, 혹은 거친 말을 사용하세요.

            ---[출력 규칙]---
            1. 결과물은 오직 [제목]과 [대본 본문]으로만 구성되어야 합니다.
            2. 첫 줄에는 '제목: <당신이 창작한 제목>' 형식으로 제목을 반드시 포함해야 합니다.
            3. 둘째 줄부터 [창작 지침]을 모두 준수한 대본 본문([상황 묘사], [등장인물], 대사, 지문)을 작성해주세요.
            4. [!!! 최종 엄금 !!!]: 대본 본문이 끝난 후, 그 어떤 메타(meta) 설명, 요약, 분석, 코멘트도 절대로 추가하지 마세요.
            """;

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

    public String testGmsApiConnection() {
        String testPrompt = "한국어로 '테스트 성공'이라고만 말해줘.";
        return sendPromptToPython(testPrompt);
    }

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

    // ✅ Ver.10 고품질 프롬프트 적용
    public Script generateAiScript(Long userId, Genre genre, String situation, String emotion, int length) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));

        // --- 새로운 프롬프트 구성 ---
        String prompt = String.format(FINAL_PROMPT,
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
