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
import SockJS from "sockjs-client";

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
  ],
};

/* STOMP WebSocket */
let stompClient = null;

/* 1) STOMP 연결 */
const connectStomp = () => {
  const wsUrl = import.meta.env.VITE_API_BASE_URL || '';
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
  const wsEndpoint = wsUrl ? `${wsUrl}/ws` : `/ws`;

  console.log('🔌 WebSocket URL:', wsEndpoint);

  stompClient = new Client({
    brokerURL: `${protocol}//${window.location.host}/ws`,
    webSocketFactory: () => new SockJS(wsEndpoint),
    onConnect: () => {
      connectionStatus.value = "연결됨";
      console.log('✅ WebSocket 연결 성공');

      stompClient.subscribe(`/topic/room/${route.params.id}`, (msg) => {
        const data = JSON.parse(msg.body);
        console.log('📩 수신:', data.type, isHost.value ? '(Host)' : '(Guest)');

        if (data.type === "offer" && !isHost.value) handleOffer(data.sdp);
        if (data.type === "answer" && isHost.value) handleAnswer(data.sdp);
        if (data.type === "ice") handleIce(data.candidate);
        if (data.type === "start" && !isHost.value) handleHostStarted();
      });
    },
    onStompError: (frame) => {
      console.error('❌ STOMP 오류:', frame);
      connectionStatus.value = "연결 실패";
    },
  });

  stompClient.activate();
};

/* 2) PeerConnection 생성 */
const createPeer = () => {
  if (peer) {
    peer.close();
  }

  peer = new RTCPeerConnection(rtcConfig);
  console.log('🔗 PeerConnection 생성');

  peer.onicecandidate = (e) => {
    if (e.candidate) {
      console.log('🧊 ICE Candidate 전송');
      stompClient.publish({
        destination: `/app/room/${route.params.id}/ice`,
        body: JSON.stringify({ candidate: e.candidate }),
      });
    }
  };

  peer.ontrack = (e) => {
    console.log('📹 원격 스트림 수신');
    remoteStream.value = e.streams[0];
    if (remoteVideo.value) remoteVideo.value.srcObject = e.streams[0];
  };

  peer.onconnectionstatechange = () => {
    console.log('🔄 연결 상태:', peer.connectionState);
    if (peer.connectionState === 'connected') {
      connectionStatus.value = '연결됨';
    } else if (peer.connectionState === 'failed') {
      connectionStatus.value = '연결 실패';
    }
  };

  if (localStream.value) {
    localStream.value.getTracks().forEach((t) => {
      peer.addTrack(t, localStream.value);
    });
    console.log('🎥 로컬 트랙 추가 완료');
  }
};

/* 3) Offer 생성 (Host만) */
const sendOffer = async () => {
  if (!isHost.value) {
    console.log('⏸️ Guest는 Offer를 보내지 않음');
    return;
  }

  console.log('📤 Offer 생성 및 전송 (Host)');
  const offer = await peer.createOffer();
  await peer.setLocalDescription(offer);

  stompClient.publish({
    destination: `/app/room/${route.params.id}/offer`,
    body: JSON.stringify({ sdp: offer }),
  });
};

/* 4) Offer 수신 → Answer 생성 (Guest만) */
const handleOffer = async (sdp) => {
  if (isHost.value) return;

  console.log('📥 Offer 수신 → Answer 생성 (Guest)');
  
  // Guest가 아직 PeerConnection을 생성하지 않았다면 생성
  if (!peer) {
    console.log('🔗 Guest: PeerConnection 생성');
    await enableCamera();
    await new Promise(resolve => setTimeout(resolve, 500));
    createPeer();
    isPracticing.value = true;
  }
  
  await peer.setRemoteDescription(new RTCSessionDescription(sdp));
  const answer = await peer.createAnswer();
  await peer.setLocalDescription(answer);

  stompClient.publish({
    destination: `/app/room/${route.params.id}/answer`,
    body: JSON.stringify({ sdp: answer }),
  });
};

/* Host 시작 알림 처리 (Guest용) */
const handleHostStarted = async () => {
  console.log('👑 Host가 연습을 시작했습니다');
};

/* 5) Answer 수신 (Host만) */
const handleAnswer = async (sdp) => {
  if (!isHost.value) return;

  console.log('📥 Answer 수신 (Host)');
  await peer.setRemoteDescription(new RTCSessionDescription(sdp));
};

/* 6) ICE 후보 수신 */
const handleIce = async (candidate) => {
  if (peer && peer.remoteDescription) {
    await peer.addIceCandidate(new RTCIceCandidate(candidate));
  }
};

/* 카메라 켜기 */
const enableCamera = async () => {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({
      video: true,
      audio: true,
    });

    localStream.value = stream;
    cameraOn.value = true;
    console.log('📷 카메라 활성화 완료');

    setTimeout(() => {
      if (localVideo.value) localVideo.value.srcObject = stream;
    }, 100);
  } catch (err) {
    console.error('❌ 카메라 권한 오류:', err);
    alert('카메라/마이크 권한이 필요합니다.');
    throw err;
  }
};

/* 카메라 토글 */
const toggleCamera = async () => {
  if (cameraOn.value) {
    localStream.value?.getTracks().forEach(t => t.stop());
    localStream.value = null;
    cameraOn.value = false;
  } else {
    await enableCamera();
  }
};

/* ⭐ 연습 시작 (Host만 호출) */
const startPractice = async () => {
  if (!isHost.value) {
    alert('Host만 연습을 시작할 수 있습니다.');
    return;
  }

  try {
    console.log('🎬 연습 시작 (Host)');

    await axios.put(
      `${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}/status`,
      { status: "active" }
    );

    // Guest에게 시작 알림
    stompClient.publish({
      destination: `/app/room/${route.params.id}/start`,
      body: JSON.stringify({ type: 'start' }),
    });

    await enableCamera();
    await new Promise(resolve => setTimeout(resolve, 500));

    createPeer();
    isPracticing.value = true;

    console.log('👑 Host: Offer 전송');
    await sendOffer();
  } catch (err) {
    console.error('❌ 연습 시작 실패:', err);
    alert('연습 시작에 실패했습니다.');
  }
};

/* ⭐ 연습 종료 */
const finishPractice = async () => {
  if (!isHost.value) {
    alert('Host만 연습을 종료할 수 있습니다.');
    return;
  }

  await axios.put(
    `${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}/status`,
    { status: "waiting" }
  );

  if (localStream.value) {
    localStream.value.getTracks().forEach((t) => t.stop());
  }

  isPracticing.value = false;
  cameraOn.value = false;
  remoteStream.value = null;

  if (peer) peer.close();
  peer = null;
};

/* 방 나가기 */
const exitRoom = () => {
  if (confirm("정말 나가시겠습니까?")) {
    if (localStream.value) {
      localStream.value.getTracks().forEach((t) => t.stop());
    }
    if (peer) peer.close();
    router.push("/rooms");
  }
};

/* 컴포넌트 mount 시 */
onMounted(async () => {
  // 현재 사용자 정보 가져오기
  const userStr = localStorage.getItem('user');
  if (!userStr) {
    alert('로그인이 필요합니다.');
    router.push('/login');
    return;
  }
  currentUser.value = JSON.parse(userStr);
  console.log('👤 현재 사용자:', currentUser.value);

  // 방 정보 가져오기
  try {
    const res = await axios.get(
      `${import.meta.env.VITE_API_BASE_URL}/api/rooms/${route.params.id}`
    );
    roomData.value = res.data;
    scriptText.value = res.data.script?.content || "대본이 없습니다.";
    console.log('🏠 방 정보:', roomData.value);
    console.log('👑 Host 여부:', isHost.value);

    // 이미 active 상태면 입장 불가
    if (res.data.status === 'active' || res.data.status === 'closed') {
      alert('이미 진행 중이거나 종료된 방입니다.');
      router.push('/rooms');
      return;
    }
  } catch (err) {
    console.error('❌ 방 정보 로드 실패:', err);
    alert('방 정보를 불러올 수 없습니다.');
    router.push('/rooms');
    return;
  }

  connectStomp();
});

onUnmounted(() => {
  console.log('🔌 컴포넌트 언마운트');
  if (peer) peer.close();
  if (localStream.value) localStream.value.getTracks().forEach((t) => t.stop());
  if (stompClient) stompClient.deactivate();
});
</script>
