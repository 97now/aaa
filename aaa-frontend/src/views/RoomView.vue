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
        <span class="text-sm text-gray-600">참가자: {{ participants.value }}</span>
      </div>
    </div>

    <!-- 메인 레이아웃 -->
    <div class="flex-1 px-4 flex gap-3 overflow-hidden">

      <!-- 왼쪽: 상대 영상 -->
      <div class="flex-1 bg-[#1E1F24] rounded-2xl shadow-lg relative overflow-hidden flex items-center justify-center">
        <video
          ref="remoteVideo"
          autoplay
          playsinline
          class="w-full h-full object-cover"
          v-if="remoteStream"
        ></video>

        <div v-else class="text-gray-200 text-center">
          <div class="text-6xl mb-3">👤</div>
          <p class="text-lg">상대방 대기 중</p>
        </div>

        <!-- 내 영상 -->
        <div class="absolute bottom-6 right-6 w-48 h-36 bg-gray-900/90 border border-white/50 rounded-lg overflow-hidden">
          <video
            ref="localVideo"
            autoplay
            muted
            playsinline
            v-if="localStream"
            class="w-full h-full object-cover"
          ></video>
        </div>
      </div>

      <!-- 오른쪽: 대본 -->
      <div class="w-[30%] bg-white rounded-xl shadow-lg p-3 flex flex-col overflow-hidden">
        <h2 class="text-base font-semibold mb-2 flex items-center gap-2 text-dark">
          <ScrollText :size="20" />
          대본
        </h2>

        <pre v-if="scriptText" class="flex-1 bg-gray-50 rounded-lg p-4 whitespace-pre-line overflow-y-auto">
          {{ scriptText }}
        </pre>
      </div>

    </div>

    <!-- 버튼 영역 -->
    <div class="px-4 py-3 flex justify-center gap-2 flex-wrap flex-shrink-0">

      <!-- 연습 시작 전 -->
      <template v-if="!isPracticing">
        <button @click="startPractice" class="btn-primary px-4 py-2 flex items-center gap-1">
          <Play :size="20" /> 연습 시작
        </button>

        <button
          @click="toggleCamera"
          :class="[
            'px-4 py-2 rounded-lg font-semibold flex items-center gap-1',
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
          class="border-2 border-amber-500 text-amber-500 px-4 py-2 rounded-lg flex items-center gap-1 hover:bg-amber-500 hover:text-white"
        >
          <Flag :size="20" /> 연습 종료
        </button>
      </template>

      <button
        @click="exitRoom"
        class="border-2 border-gray-400 text-gray-600 px-4 py-2 rounded-lg flex items-center gap-1 hover:bg-gray-400 hover:text-white"
      >
        <DoorOpen :size="20" /> 방 나가기
      </button>

    </div>

  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Drama, ScrollText, Play, Video, VideoOff, Flag, DoorOpen } from "lucide-vue-next";
import axios from "axios";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

const route = useRoute();
const router = useRouter();

/* 상태 */
const scriptText = ref("");
const participants = ref(0);
const connectionStatus = ref("연결 대기 중");

const localStream = ref(null);
const remoteStream = ref(null);
const localVideo = ref(null);
const remoteVideo = ref(null);

const cameraOn = ref(false);
const isPracticing = ref(false);

let peer = null;
let role = null;  // caller or callee
let stompClient = null;

/* ICE 서버 */
const rtcConfig = {
  iceServers: [
    { urls: "stun:stun.l.google.com:19302" },
    { urls: "stun:stun1.l.google.com:19302" }
  ]
};

/* --------- 1) WebSocket 연결 ---------- */
const connectStomp = () => {
  stompClient = new Client({
    webSocketFactory: () => new SockJS(`${import.meta.env.VITE_API_BASE_URL}/ws`),

    onConnect: () => {
      connectionStatus.value = "연결됨";

      stompClient.subscribe(`/topic/room/${route.params.id}`, (msg) => {
        const data = JSON.parse(msg.body);

        if (data.type === "join") handleJoin();
        if (data.type === "ready") handleReady();
        if (data.type === "offer") handleOffer(data.sdp);
        if (data.type === "answer") handleAnswer(data.sdp);
        if (data.type === "ice") handleIce(data.candidate);
      });

      sendJoin();
    }
  });

  stompClient.activate();
};

const sendJoin = () => {
  stompClient.publish({
    destination: `/app/room/${route.params.id}/join`,
    body: JSON.stringify({})
  });
};

/* --------- 2) Join 처리 → 역할 배정 ---------- */
const handleJoin = () => {
  participants.value++;

  if (participants.value === 1) role = "caller";
  if (participants.value === 2) {
    role = "callee";
    sendReady();
  }
};

const sendReady = () => {
  stompClient.publish({
    destination: `/app/room/${route.params.id}/ready`,
    body: JSON.stringify({})
  });
};

const handleReady = () => {
  if (role === "caller") sendOffer();
};

/* --------- 3) PeerConnection ---------- */
const createPeer = () => {
  peer = new RTCPeerConnection(rtcConfig);

  peer.onicecandidate = (e) => {
    if (e.candidate) {
      stompClient.publish({
        destination: `/app/room/${route.params.id}/ice`,
        body: JSON.stringify({ candidate: e.candidate })
      });
    }
  };

  peer.ontrack = (e) => {
    remoteStream.value = e.streams[0];
    if (remoteVideo.value) remoteVideo.value.srcObject = e.streams[0];
  };

  if (localStream.value) {
    localStream.value.getTracks().forEach((t) => {
      peer.addTrack(t, localStream.value);
    });
  }
};

/* --------- 4) Offer / Answer ---------- */
const sendOffer = async () => {
  const offer = await peer.createOffer();
  await peer.setLocalDescription(offer);

  stompClient.publish({
    destination: `/app/room/${route.params.id}/offer`,
    body: JSON.stringify({ sdp: offer })
  });
};

const handleOffer = async (sdp) => {
  await peer.setRemoteDescription(new RTCSessionDescription(sdp));

  const answer = await peer.createAnswer();
  await peer.setLocalDescription(answer);

  stompClient.publish({
    destination: `/app/room/${route.params.id}/answer`,
    body: JSON.stringify({ sdp: answer })
  });
};

const handleAnswer = async (sdp) => {
  await peer.setRemoteDescription(new RTCSessionDescription(sdp));
};

const handleIce = async (candidate) => {
  await peer.addIceCandidate(new RTCIceCandidate(candidate));
};

/* --------- 5) Camera Control ---------- */
const enableCamera = async () => {
  const stream = await navigator.mediaDevices.getUserMedia({
    video: true,
    audio: true
  });

  localStream.value = stream;
  cameraOn.value = true;

  setTimeout(() => {
    if (localVideo.value) localVideo.value.srcObject = stream;
  }, 200);
};

const toggleCamera = async () => {
  if (!cameraOn.value) return enableCamera();

  localStream.value.getTracks().forEach((t) => t.stop());
  cameraOn.value = false;
};

/* --------- 6) 연습 시작 / 종료 ---------- */
const startPractice = async () => {
  await enableCamera();

  await axios.put(`${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}/enter`);

  isPracticing.value = true;

  createPeer();

  if (role === "caller") sendOffer();
};

const finishPractice = async () => {
  await axios.put(`${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}/leave`);

  if (localStream.value) localStream.value.getTracks().forEach((t) => t.stop());

  isPracticing.value = false;
  cameraOn.value = false;

  if (peer) peer.close();
};

/* --------- 7) 방 나가기 ---------- */
const exitRoom = () => {
  if (confirm("정말 나가시겠습니까?")) {
    finishPractice();
    router.push("/rooms");
  }
};

/* --------- 8) mount ---------- */
onMounted(async () => {
  connectStomp();

  const res = await axios.get(`${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}`);
  scriptText.value = res.data.script?.content || "";
});

/* --------- 9) unmount ---------- */
onUnmounted(() => {
  if (peer) peer.close();
  if (localStream.value) localStream.value.getTracks().forEach((t) => t.stop());
});
</script>
