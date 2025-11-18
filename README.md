# AAA AI Acting Academy (aaa)

AI 기반 연기 연습 플랫폼

## 프로젝트 개요
AI Acting Academy는 배우 지망생이 **AI가 생성한 대본으로 화면에서 연기 연습을 진행하고, WebRTC 기반 1:1 연습방에서 호스트/게스트가 실시간으로 호흡을 맞출 수 있도록 지원**하는 프로젝트입니다.

## 🛠️ Tech Stack
- **Frontend:** Vue 3 (Vite + Tailwind)
- **Backend:** Spring Boot 3.3.x (Java 17, STOMP WebSocket)
- **GMS Proxy:** FastAPI + LangChain(OpenAI 호환 SSAFY GMS)
- **Database:** MySQL 8.0.23
- **Infra:** Docker, Jenkins, Nginx, EC2, Coturn

## ✨ 주요 기능
- **AI 대본 생성:** 상황·감정·장르 입력 → `aaa-gms-proxy`가 SSAFY GMS에 프롬프트를 전달하고, `AiScriptService`가 대본을 저장/반환합니다.
- **연습방 매칭:** `/api/rooms` REST API로 방 생성/조회/상태 변경(`waiting → active → closed`)을 관리합니다.
- **실시간 연기:** `WebSocketConfig`에서 `/ws` STOMP 엔드포인트를 열어 연습 시작/종료, 참가자 갱신, offer/answer/ICE 교환을 처리합니다.
- **TURN/STUN 연동:** `RoomView.vue`의 `rtcConfig`에서 구글 STUN과 Coturn 서버를 사용해 네트워크 환경에 구애받지 않는 미디어 세션을 수립합니다.

## 🚀 Quick Start
```bash
docker compose up -d         # 전체 스택 기동
docker compose logs -f backend
```

컨테이너에는 다음 이미지가 포함됩니다.

| 서비스 | 포트 | 설명 |
| --- | --- | --- |
| backend | 8081→8080 | Spring Boot API + STOMP |
| frontend | 5173→80 | Vite 빌드 산출물 |
| db | 3306 | MySQL 8.0.23 |
| gms-proxy | 8000 | FastAPI → SSAFY GMS |
| nginx | 8088→80 | `/api`, `/ws`, 정적 자원 프록시 |

## 📂 프로젝트 구조
```text
├── aaa-backend/        # Spring Boot 3.3 + JPA + STOMP 설정 (WebSocketConfig)
├── aaa-frontend/       # Vue 3 + Tailwind, RoomView.vue에서 WebRTC/연습 로직 구현
├── aaa-gms-proxy/      # FastAPI, ChatOpenAI로 SSAFY GMS에 프롬프트 전달
├── nginx/default.conf  # /api, /ws, / 프록시 & 업그레이드 헤더
├── TURN_SERVER_SETUP.md# Coturn 구성 가이드
├── docker-compose.yml  # 전체 서비스를 한 번에 기동
└── README.md
```

## 🔐 환경 변수
| 위치 | 키 | 설명 |
| --- | --- | --- |
| 루트 `.env` 또는 실행 환경 | `OPENAI_API_KEY` | `spring.openai.api.key`에 매핑되어 AI 프롬프트 호출 시 사용됩니다. |
| `aaa-gms-proxy/.env` | `GMS_KEY` (필수), `MODEL_NAME`(선택) | FastAPI 프록시에서 SSAFY GMS 인증과 모델 선택에 사용됩니다. |
| `aaa-frontend/.env*` | `VITE_API_BASE_URL` | 프런트엔드에서 REST/STOMP 요청을 보낼 백엔드 URL을 지정합니다. |

> docker compose를 사용할 경우 `OPENAI_API_KEY`를 호스트 환경 또는 `.env`에 정의하면 `backend` 컨테이너 환경 변수로 자동 전달됩니다.

## 👩‍💻 개발 및 실행 가이드
### 1. Docker Compose (권장)
```bash
# aaa-gms-proxy/.env에 GMS_KEY, MODEL_NAME 등을 먼저 입력
OPENAI_API_KEY=... docker compose up -d            # 또는 .env 파일에 정의
```

### 2. 로컬 개발 (프런트/백 분리)
프런트엔드
```bash
cd aaa-frontend
npm install
npm run dev        # http://localhost:5173
```

백엔드
```bash
cd aaa-backend
./gradlew bootRun  # or gradlew.bat bootRun
```
> `application.yml` 기본값은 `jdbc:mysql://localhost:3306/ai_acting_studio`를 사용합니다. 로컬 MySQL이 없다면 Docker Compose의 `db` 서비스를 그대로 활용하고, `SPRING_DATASOURCE_URL/USERNAME/PASSWORD` 환경 변수로 덮어쓰세요.

GMS Proxy
```bash
cd aaa-gms-proxy
pip install -r requirements.txt
uvicorn main:app --reload --port 8000
```
백엔드 `AiScriptService`는 기본적으로 `http://localhost:8000/generate`(Compose에서는 `http://gms-proxy:8000/generate`)로 요청을 보냅니다.

## 📡 WebRTC & 실시간 동작 요약
1. 방 접속 시 `RoomView.vue`가 `/api/rooms/{id}`로 방 상태와 대본(`script.content`)을 불러옵니다.
2. STOMP 클라이언트가 `/ws` 엔드포인트에 연결되고 `/topic/room/{id}`를 구독합니다.
3. 호스트가 “연습 시작”을 누르면 `/app/room/{id}/start` 메시지를 발행하고, REST API로 방 상태를 `active`로 변경합니다.
4. WebRTC Offer/Answer/ICE는 동일한 STOMP 채널을 사용하며, Coturn 정보(`turn:k13a403.p.ssafy.io:3478`, `username=aaa`, `credential=aaa123!@#`)를 이용해 NAT 뒤에서도 연결됩니다.
5. 종료 시 모든 트랙과 PeerConnection을 정리하고 방 상태를 `waiting`으로 되돌립니다.

## 🌐 인프라 참고
- `nginx/default.conf`는 `/ws` 업그레이드 헤더와 `/api` 프록시를 미리 정의하고 있으니 운영 배포 시 그대로 사용하거나 도메인만 교체하면 됩니다.
- TURN 서버 구성 방법은 `TURN_SERVER_SETUP.md`에 단계별로 정리되어 있으며, Coturn 활성화와 AWS 보안 그룹 설정까지 포함되어 있습니다.

## Vue 3 + Vite 참고 자료
This template uses Vue 3 `<script setup>` SFCs, check out the [script setup docs](https://v3.vuejs.org/api/sfc-script-setup.html#sfc-script-setup) to learn more.

Learn more about IDE Support for Vue in the [Vue Docs Scaling up Guide](https://vuejs.org/guide/scaling-up/tooling.html#ide-support).
