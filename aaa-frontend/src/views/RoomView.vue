<template>
  <div class="bg-cream flex flex-col h-screen overflow-hidden">
    <!-- 제목 영역 -->
    <div class="px-4 py-2 flex justify-between items-center flex-shrink-0">
      <h1 class="text-lg font-bold flex items-center gap-2 text-dark">
        <Drama :size="20" />
        <span>연기 연습실</span>
      </h1>
      <div class="flex items-center gap-2">
        <span :class="connectionStatus === '연결됨' ? 'text-green-600' : 'text-gray-500'" class="text-sm">
          ● {{ connectionStatus }}
        </span>
        <span class="text-sm text-gray-600">
          참가자: {{ participants.length }}명
        </span>
      </div>
    </div>

    <!-- 메인 레이아웃 -->
    <div class="flex-1 px-4 flex gap-3 overflow-hidden">
      <!-- 왼쪽: 비디오 영역 -->
      <div class="flex-1 bg-[#1E1F24] rounded-2xl shadow-lg relative overflow-hidden flex items-center justify-center">
        <video
          v-if="remoteStream"
          ref="remoteVideo"
          autoplay
          playsinline
          class="w-full h-full object-cover"
        ></video>

        <div v-else class="text-gray-200 text-center">
          <div class="text-6xl mb-3">👤</div>
          <p class="text-lg">상대방 대기 중</p>
        </div>

        <!-- 내 카메라 preview -->
        <div class="absolute bottom-6 right-6 w-48 h-36 bg-gray-900/90 border border-white/50 rounded-lg shadow-lg overflow-hidden">
          <video
            v-if="localStream"
            ref="localVideo"
            autoplay
            muted
            playsinline
            class="w-full h-full object-cover"
          ></video>
        </div>
      </div>

      <!-- 오른쪽: 대본 영역 -->
      <div class="w-[30%] bg-white rounded-xl shadow-lg p-3 flex flex-col overflow-hidden">
        <h2 class="text-base font-semibold mb-2 flex items-center gap-2 text-dark flex-shrink-0">
          <ScrollText :size="20" />
          <span>대본</span>
        </h2>

        <div class="flex-1 overflow-y-auto">
          <pre v-if="scriptText" class="bg-gray-50 rounded-lg p-4 whitespace-pre-line">{{ scriptText }}</pre>
          <div v-else class="h-full flex items-center justify-center text-gray-400 italic">
            등록된 대본이 없습니다.
          </div>
        </div>
      </div>
    </div>

    <!-- 버튼 영역 -->
    <div class="px-4 py-3 flex justify-center gap-2 flex-wrap flex-shrink-0">

      <!-- 연습 전 -->
      <template v-if="!isPracticing">
        <!-- Host만 연습 시작 버튼 보임 -->
        <button 
          v-if="isHost" 
          @click="startPractice" 
          class="btn-primary px-4 py-2 flex items-center gap-1 text-sm"
        >
          <Play :size="20" />
          연습 시작
        </button>

        <!-- Guest는 대기 메시지 -->
        <div v-else class="text-gray-600 text-sm px-4 py-2">
          호스트가 연습을 시작할 때까지 대기해주세요...
        </div>

        <button
          @click="toggleCamera"
          :class="[
            'px-4 py-2 text-sm rounded-lg font-semibold flex items-center gap-1',
            cameraOn ? 'bg-gray-600 text-white' : 'btn-outline'
          ]"
        >
          <component :is="cameraOn ? VideoOff : Video" :size="20" />
          {{ cameraOn ? '카메라 끄기' : '카메라 켜기' }}
        </button>
      </template>

      <!-- 연습 중 -->
      <template v-else>
        <button
          @click="finishPractice"
          class="border-2 border-amber-500 text-amber-500 px-4 py-2 rounded-lg flex items-center gap-1 text-sm hover:bg-amber-500 hover:text-white"
        >
          <Flag :size="20" />
          연습 종료
        </button>
      </template>

      <button
        @click="exitRoom"
        class="border-2 border-gray-400 text-gray-600 px-4 py-2 rounded-lg text-sm flex items-center gap-1 hover:bg-gray-400 hover:text-white"
      >
        <DoorOpen :size="20" />
        방 나가기
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Drama,
  ScrollText,
  Play,
  Video,
  VideoOff,
  Flag,
  DoorOpen,
} from "lucide-vue-next";
import axios from "axios";
import { Client } from "@stomp/stompjs";

const route = useRoute();
const router = useRouter();

/* 상태 */
const roomData = ref(null);
const currentUser = ref(null);
const scriptText = ref("");
const localStream = ref(null);
const remoteStream = ref(null);

const localVideo = ref(null);
const remoteVideo = ref(null);

const cameraOn = ref(false);
const isPracticing = ref(false);

const participants = ref([]);
const connectionStatus = ref("연결 대기 중");
const iceCandidateQueue = ref([]);

/* Host 여부 판단 */
const isHost = computed(() => {
  return roomData.value && currentUser.value && 
         roomData.value.host.id === currentUser.value.id;
});

/* peerConnection */
let peer = null;

const rtcConfig = {
  iceServers: [
    { urls: "stun:stun.l.google.com:19302" },
    { urls: "stun:stun1.l.google.com:19302" },
    {
      urls: "turn:openrelay.metered.ca:80",
      username: "openrelayproject",
      credential: "openrelayproject"
    },
    {
      urls: "turn:openrelay.metered.ca:443",
      username: "openrelayproject",
      credential: "openrelayproject"
    },
    {
      urls: "turn:openrelay.metered.ca:443?transport=tcp",
      username: "openrelayproject",
      credential: "openrelayproject"
    },
    // 추가 TURN 서버
    {
      urls: "turn:numb.viagenie.ca",
      username: "webrtc@live.com",
      credential: "muazkh"
    }
  ],
  iceCandidatePoolSize: 10,
  iceTransportPolicy: "all",
  bundlePolicy: "max-bundle",
  rtcpMuxPolicy: "require"
};

/* STOMP WebSocket */
let stompClient = null;
let remoteDescriptionSet = false;

/* 1) STOMP 연결 (순수 WebSocket) */
const connectStomp = () => {
  const base = import.meta.env.VITE_API_BASE_URL;
  const wsUrl = base.replace("https", "wss").replace("http", "ws");

  stompClient = new Client({
    webSocketFactory: () => new WebSocket(`${wsUrl}/ws`),
    onConnect: () => {
      connectionStatus.value = "연결됨";
      console.log("✅ WebSocket 연결 성공");

      stompClient.subscribe(`/topic/room/${route.params.id}`, (msg) => {
        const data = JSON.parse(msg.body);
        console.log("📩 받은 메시지:", data);

        if (data.type === "offer" && !isHost.value) handleOffer(data.sdp);
        if (data.type === "answer" && isHost.value) handleAnswer(data.sdp);
        if (data.type === "ice") handleIce(data.candidate);
        if (data.type === "start" && !isHost.value) handleHostStarted();
        if (data.type === "join") updateParticipants();
      });

      // 입장 알림
      stompClient.publish({
        destination: `/app/room/${route.params.id}/join`,
        body: JSON.stringify({ type: "join", userId: currentUser.value.id }),
      });
      updateParticipants();
    },

    onStompError: () => (connectionStatus.value = "연결 실패"),
  });

  stompClient.activate();
};

/* 2) PeerConnection 생성 */
const createPeer = () => {
  if (peer) peer.close();

  peer = new RTCPeerConnection(rtcConfig);
  console.log("🔗 PeerConnection 생성됨");

  peer.onicecandidate = (e) => {
    if (e.candidate) {
      console.log("🧑 ICE 후보 타입:", e.candidate.type, e.candidate.candidate.substring(0, 50));
      stompClient.publish({
        destination: `/app/room/${route.params.id}/ice`,
        body: JSON.stringify({ candidate: e.candidate }),
      });
    } else {
      console.log("✅ ICE 후보 수집 완료");
    }
  };

  peer.ontrack = (e) => {
    console.log("📹 상대방 트랙 수신:", e.track.kind);
    console.log("🎞️ Stream:", e.streams[0]);
    
    remoteStream.value = e.streams[0];
    
    // 비디오 엘리먼트에 즉시 바인딩
    setTimeout(() => {
      if (remoteVideo.value && e.streams[0]) {
        remoteVideo.value.srcObject = e.streams[0];
        remoteVideo.value.play().catch(err => console.error("재생 실패:", err));
        console.log("✅ remoteVideo에 stream 바인딩 완료", {
          videoElement: !!remoteVideo.value,
          stream: e.streams[0],
          tracks: e.streams[0].getTracks().length
        });
      } else {
        console.error("❌ remoteVideo 바인딩 실패:", {
          videoElement: !!remoteVideo.value,
          stream: !!e.streams[0]
        });
      }
    }, 100);
  };

  peer.onconnectionstatechange = () => {
    console.log("🔌 연결 상태:", peer.connectionState);
    if (peer.connectionState === "connected") {
      console.log("🎉 WebRTC 연결 성공!");
    }
    if (peer.connectionState === "failed") {
      console.error("❌ WebRTC 연결 실패");
    }
  };
  
  peer.onicegatheringstatechange = () => {
    console.log("📦 ICE 수집 상태:", peer.iceGatheringState);
    if (peer.iceGatheringState === "complete") {
      console.log("✅ ICE 후보 수집 완료");
    }
  };
  
  // ICE checking 타임아웃 (30초)
  const iceTimeout = setTimeout(() => {
    if (peer && peer.iceConnectionState === "checking") {
      console.error("⏰ ICE 연결 타임아웃 - 재시도");
      peer.restartIce();
    }
  }, 30000);
  
  // 연결 성공 시 타임아웃 취소
  const originalOnIceChange = peer.oniceconnectionstatechange;
  peer.oniceconnectionstatechange = (e) => {
    if (originalOnIceChange) originalOnIceChange(e);
    if (peer.iceConnectionState === "connected" || peer.iceConnectionState === "completed") {
      clearTimeout(iceTimeout);
    }
  };
  
  peer.oniceconnectionstatechange = () => {
    console.log("🧊 ICE 연결 상태:", peer.iceConnectionState);
    
    if (peer.iceConnectionState === "failed") {
      console.error("❌ ICE 연결 실패 - ICE restart 시도");
      peer.restartIce();
    }
    
    if (peer.iceConnectionState === "disconnected") {
      console.warn("⚠️ ICE 연결 끊김 - 5초 후 재시도");
      setTimeout(() => {
        if (peer && peer.iceConnectionState === "disconnected") {
          peer.restartIce();
        }
      }, 5000);
    }
    
    if (peer.iceConnectionState === "connected" || peer.iceConnectionState === "completed") {
      console.log("🎉 ICE 연결 성공!");
    }
  };
};

/* Offer 생성 (Host) */
const sendOffer = async () => {
  const offer = await peer.createOffer();
  await peer.setLocalDescription(offer);

  stompClient.publish({
    destination: `/app/room/${route.params.id}/offer`,
    body: JSON.stringify({ sdp: offer }),
  });
};

/* Offer 수신 → Answer 생성 (Guest) */
const handleOffer = async (sdp) => {
  console.log("🎯 Guest: Offer 받음");
  
  // 카메라 먼저 켜기
  await enableCamera();
  
  // PeerConnection 생성 (이제 localStream이 있음)
  if (!peer) createPeer();
  
  // 트랙이 제대로 추가되었는지 확인
  if (localStream.value && peer) {
    localStream.value.getTracks().forEach((t) => {
      peer.addTrack(t, localStream.value);
      console.log("✅ Guest 트랙 추가:", t.kind);
    });
  }

  await peer.setRemoteDescription(new RTCSessionDescription(sdp));
  remoteDescriptionSet = true;
  await processIceCandidateQueue();

  const answer = await peer.createAnswer();
  await peer.setLocalDescription(answer);
  console.log("📤 Guest: Answer 전송");

  stompClient.publish({
    destination: `/app/room/${route.params.id}/answer`,
    body: JSON.stringify({ sdp: answer }),
  });
};

/* Answer 수신 (Host) */
const handleAnswer = async (sdp) => {
  if (!peer || peer.signalingState !== "have-local-offer") return;
  await peer.setRemoteDescription(new RTCSessionDescription(sdp));
  remoteDescriptionSet = true;
  await processIceCandidateQueue();
};

/* ICE 후보 수신 */
const handleIce = async (candidate) => {
  if (!peer) return;
  
  if (remoteDescriptionSet) {
    try {
      await peer.addIceCandidate(new RTCIceCandidate(candidate));
    } catch (e) {
      console.error("ICE 후보 추가 실패:", e);
    }
  } else {
    iceCandidateQueue.value.push(candidate);
  }
};

/* 큐에 쌓인 ICE 후보 처리 */
const processIceCandidateQueue = async () => {
  while (iceCandidateQueue.value.length > 0) {
    const candidate = iceCandidateQueue.value.shift();
    try {
      await peer.addIceCandidate(new RTCIceCandidate(candidate));
    } catch (e) {
      console.error("큐 ICE 후보 추가 실패:", e);
    }
  }
};

/* 카메라 활성화 */
const enableCamera = async () => {
  if (localStream.value) return;
  
  const stream = await navigator.mediaDevices.getUserMedia({
    video: true,
    audio: true,
  });
  localStream.value = stream;
  cameraOn.value = true;

  setTimeout(() => {
    if (localVideo.value) localVideo.value.srcObject = stream;
  }, 100);
};

/* 카메라 토글 */
const toggleCamera = async () => {
  if (cameraOn.value) {
    if (localStream.value) {
      localStream.value.getTracks().forEach(t => t.stop());
      localStream.value = null;
    }
    cameraOn.value = false;
  } else {
    await enableCamera();
  }
};

/* Host 시작 처리 (Guest) */
const handleHostStarted = async () => {
  isPracticing.value = true;
};

/* 참가자 수 업데이트 */
const updateParticipants = () => {
  if (roomData.value) {
    participants.value = [roomData.value.host, roomData.value.guest].filter(Boolean);
  }
};

/* 연습 시작 */
const startPractice = async () => {
  console.log("🎬 Host: 연습 시작");
  
  await axios.put(
    `${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}/status`,
    { status: "active" }
  );

  await enableCamera();
  createPeer();
  
  // 트랙 추가
  if (localStream.value) {
    localStream.value.getTracks().forEach((t) => {
      peer.addTrack(t, localStream.value);
      console.log("✅ Host 트랙 추가:", t.kind);
    });
  }
  
  remoteDescriptionSet = false;
  iceCandidateQueue.value = [];
  await sendOffer();
  console.log("📤 Host: Offer 전송");
  isPracticing.value = true;

  stompClient.publish({
    destination: `/app/room/${route.params.id}/start`,
    body: JSON.stringify({ type: "start" }),
  });
};

/* 연습 종료 */
const finishPractice = async () => {
  await axios.put(
    `${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}/status`,
    { status: "waiting" }
  );
  if (localStream.value) localStream.value.getTracks().forEach((t) => t.stop());
  if (peer) peer.close();
  isPracticing.value = false;
};

/* 방 나가기 */
const exitRoom = () => {
  if (localStream.value) localStream.value.getTracks().forEach((t) => t.stop());
  if (peer) peer.close();
  router.push("/rooms");
};

/* Mount */
onMounted(async () => {
  const userStr = localStorage.getItem("user");
  if (!userStr) return router.push("/login");

  currentUser.value = JSON.parse(userStr);

  const res = await axios.get(
    `${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}`
  );
  roomData.value = res.data;
  scriptText.value = res.data.script?.content;
  updateParticipants();

  connectStomp();
});

/* Unmount */
onUnmounted(() => {
  if (peer) peer.close();
  if (localStream.value) localStream.value.getTracks().forEach((t) => t.stop());
  if (stompClient) stompClient.deactivate();
});
</script>
