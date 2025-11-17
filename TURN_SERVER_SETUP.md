# TURN 서버 설치 가이드 (EC2)

## 1. EC2 SSH 접속
```bash
ssh -i "K13A403T.pem" ubuntu@k13a403.p.ssafy.io
```

## 2. Coturn 설치
```bash
sudo apt update
sudo apt install -y coturn
```

## 3. Coturn 설정
```bash
sudo nano /etc/turnserver.conf
```

다음 내용 추가:
```conf
# 외부 IP (EC2 공인 IP)
external-ip=YOUR_EC2_PUBLIC_IP

# 리스닝 포트
listening-port=3478
tls-listening-port=5349

# Realm
realm=k13a403.p.ssafy.io

# 인증 정보
user=aaa:aaa123!@#
lt-cred-mech

# 로그
verbose
log-file=/var/log/turnserver.log

# 릴레이 IP 범위
min-port=49152
max-port=65535

# 보안
fingerprint
no-multicast-peers
```

## 4. Coturn 활성화
```bash
sudo nano /etc/default/coturn
```

다음 줄 주석 해제:
```
TURNSERVER_ENABLED=1
```

## 5. 방화벽 포트 열기
AWS 콘솔 → EC2 → 보안 그룹:
- UDP 3478 (TURN)
- TCP 3478 (TURN)
- UDP 5349 (TURNS)
- TCP 5349 (TURNS)
- UDP 49152-65535 (릴레이)

## 6. Coturn 시작
```bash
sudo systemctl start coturn
sudo systemctl enable coturn
sudo systemctl status coturn
```

## 7. 프론트엔드 설정 변경
`aaa-frontend/src/views/RoomView.vue`:
```javascript
const rtcConfig = {
  iceServers: [
    { urls: "stun:stun.l.google.com:19302" },
    {
      urls: "turn:k13a403.p.ssafy.io:3478",
      username: "aaa",
      credential: "aaa123!@#"
    }
  ]
};
```

## 8. 테스트
https://webrtc.github.io/samples/src/content/peerconnection/trickle-ice/
에서 TURN 서버 테스트
