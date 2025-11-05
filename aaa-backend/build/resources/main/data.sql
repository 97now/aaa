-- data.sql: 애플리케이션 시작 시 실행될 초기 데이터

-- 테스트용 User 데이터 (중복 삽입 방지)
INSERT INTO user (id, email, password, nickname, created_at) VALUES (1, 'test@example.com', 'password123', '테스트유저', NOW()) ON DUPLICATE KEY UPDATE email='test@example.com';