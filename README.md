# 🎬 AI Acting Academy (aaa)

AI 기반 연기 연습 플랫폼

## 🎯 프로젝트 개요
AI Acting Academy는 배우 지망생이 **AI가 생성한 대본으로 연기 연습을 하고, WebRTC로 1:1 연습방을 연결**할 수 있는 플랫폼입니다.

## ⚙️ Tech Stack
- **Frontend:** Vue 3 (Vite + Tailwind)
- **Backend:** Spring Boot 3.5.6 (Java 17)
- **Database:** MySQL 8.0.23
- **Infra:** Docker, Jenkins, Nginx, EC2

## 🧩 주요 기능
- **AI 대본 생성:** 상황·감정·장르 입력 시 OpenAI API로 대본 자동 생성  
- **연기 연습방:** WebRTC 기반 1:1 실시간 연습 (STUN 서버만 사용)  


## 🚀 Quick Start
```bash
docker compose up -d
```

## Vue 3 + Vite

This template uses Vue 3 `<script setup>` SFCs, check out the [script setup docs](https://v3.vuejs.org/api/sfc-script-setup.html#sfc-script-setup) to learn more.

Learn more about IDE Support for Vue in the [Vue Docs Scaling up Guide](https://vuejs.org/guide/scaling-up/tooling.html#ide-support).
