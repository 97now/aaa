# 🎭 AI Acting Academy (AAA)

**AI Acting Academy**는 **AI가 생성한 대본으로 WebRTC 기반 1:1 실시간 연기 연습을 할 수 있는 플랫폼**입니다.

사용자는 상황·감정·장르를 입력해 AI가 만든 대본으로 연기 연습 방을 만들고, 다른 사람과 실시간 화상 연기를 진행할 수 있습니다.

---

## 🚀 주요 기능

### 🤖 AI 대본 생성

- 상황, 감정, 글자수 입력
- SSAFY GMS(OpenAI) 기반 고품질 시나리오 생성
- 대본 자동 저장 및 조회 가능

### 🎥 WebRTC 기반 연기 연습방

- Host가 방을 생성하여 Guest를 초대
- STOMP WebSocket 기반 시그널링
- Offer/Answer/ICE 교환을 통한 1:1 P2P 연결
- 실시간 카메라·마이크 스트리밍

### 📚 대본 관리

- 생성된 대본 저장
- 목록 조회
- 좋아요 기능 지원

### 👤 사용자 관리

- 회원가입, 로그인
- BCrypt 비밀번호 암호화

---

# 🧱 기술 스택

## 🎨 Frontend

- Vue 3 (Composition API, `<script setup>`)
- Vite (rolldown-vite)
- Tailwind CSS
- Vue Router
- Axios
- STOMP.js
- Lucide Icons

## ⚙ Backend

- Spring Boot 3.3.1
- Java 17
- Spring WebSocket (STOMP)
- Spring Data JPA
- Spring Security
- MySQL 8.0
- Lombok
- BCrypt PasswordEncoder

## 🏗 Infrastructure

- Docker / Docker Compose
- Nginx Reverse Proxy
- Jenkins CI/CD
- AWS EC2

## 🤖 AI Proxy

- Python FastAPI
- LangChain OpenAI
- SSAFY GMS API

---

# 🏛 시스템 아키텍처

```
                   ┌────────────────────────────┐
                   │           Nginx             │
                   │   / → FE  /api → BE         │
                   │   /ws → WebSocket           │
                   └────────────┬────────────────┘
                                │
       ┌──────────────┬─────────┴─────────┬──────────────┐
       │               │                   │              │
┌────────────┐  ┌────────────┐     ┌────────────┐   ┌─────────────┐
│ Frontend   │  │ Backend    │     │   MySQL     │   │ GMS Proxy   │
│   (5173)   │  │   (8081)   │     │   (3306)    │   │   (8000)    │
└────────────┘  └────────────┘     └────────────┘   └─────────────┘

```

---

# 🗂 데이터베이스 구조

## 📌 주요 엔티티

### **User**

- id
- email
- password(BCrypt)
- nickname
- createdAt

### **Script**

- id
- title
- content
- summary
- genre_id(FK)
- user_id(FK)
- likeCount

### **Room**

- id
- roomUuid(UUID)
- script_id(FK)
- host_id(FK)
- status (waiting/active/closed)
- currentCount
- participantCount

### **Genre**

- id
- nameKo
- nameEn

---

# 🔌 API 주요 엔드포인트

## 👤 사용자

| Method | Endpoint | 설명 |
| --- | --- | --- |
| POST | /api/users/register | 회원가입 |
| POST | /api/users/login | 로그인 |

## 🎭 장르

| GET | /api/genres | 장르 목록 |

## ✍️ 대본 관리

| Method | Endpoint | 설명 |
| --- | --- | --- |
| POST | /api/scripts | 대본 저장 |
| GET | /api/scripts | 대본 목록 |

## 🤖 AI 대본 생성

| Method | Endpoint | 설명 |
| --- | --- | --- |
| POST | /api/ai/generate | AI 대본 생성 |
| GET | /api/ai/test-gms | GMS 연결 테스트 |

## 🎥 연기 연습방(Room)

| Method | Endpoint | 설명 |
| --- | --- | --- |
| POST | /api/rooms | 방 생성 |
| GET | /api/rooms | 방 목록 |
| GET | /api/rooms/{id} | 방 상세 |
| PUT | /api/rooms/{id}/status | 상태 변경 |

## ❤️ 좋아요

| Method | Endpoint | 설명 |
| --- | --- | --- |
| POST | /api/likes | 좋아요 증가 |

---

# 🔁 WebSocket (STOMP) 구조

### 📤 Publish (Client → Server)

- `/app/room/{roomId}/offer`
- `/app/room/{roomId}/answer`
- `/app/room/{roomId}/ice`
- `/app/room/{roomId}/start`

### 📥 Subscribe (Server → Client)

- `/topic/room/{roomId}`

---

# 🤖 AI 대본 생성 흐름

1. 사용자 입력
2. `/api/ai/generate` 요청
3. Spring Backend → 프롬프트 생성
4. FastAPI Proxy로 전달
5. Proxy → GMS(OpenAI) API 호출
6. 응답 파싱 및 제목 추출
7. Script DB 저장
8. FE로 결과 반환

---

# 🎬 WebRTC 시그널링 흐름

1. Host 방 생성
2. Guest 입장
3. 양쪽 WebSocket 연결
4. Host → Offer 전송
5. Guest → Answer 응답
6. 양쪽 ICE Candidate 교환
7. WebRTC P2P 연결 성공 (카메라/오디오)

---

# 🐳 Docker & 배포

### Front / Back / DB / Proxy 모두 Dockerized

- `/api` → Backend 컨테이너
- `/ws` → WebSocket 컨테이너 (Spring WebSocket)
- `/` → Frontend 정적 파일

### Jenkins 자동 배포 파이프라인

- GitLab push → Jenkins webhook
- Front/Back 개별 빌드
- Docker Compose로 재배포

---

# 📌 프로젝트 목표

- AI를 통한 대본 생성 자동화
- 실시간 1:1 연기 연습 환경 제공
- 배우 지망생, 연기 연습자, 크리에이터에게 새로운 연기 경험 제공

---

# 📦 로컬 실행 방법

## Backend

```bash
cd aaa-backend
./gradlew build
java -jar build/libs/backend.jar
```

## Frontend

```bash
cd aaa-frontend
npm install
npm run dev
```

## AI Proxy

```bash
cd gms-proxy
uvicorn main:app --reload --port 8000
```

## Docker Compose (전체 실행)

```bash
docker compose up --build -d
```

---

# 👥 팀 구성 (예시)

- **Infra :** 김현재
- **Frontend:** 이승원 / 정준웅 / 이재호
- **Backend:** 김현재 / 이소미
- **AI & Proxy:** 김현재 / 문종원

---

# 📜 라이선스

MIT License