package com.aaa.controller;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class WebRtcSignalController {

    private final SimpMessagingTemplate messagingTemplate;

    public WebRtcSignalController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // JOIN → 인원 증가 브로드캐스트
    @MessageMapping("/room/{roomId}/join")
    public void join(@DestinationVariable String roomId,
                     @Payload Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                Map.of("type", "join")
        );
    }

    // 준비 완료
    @MessageMapping("/room/{roomId}/ready")
    public void ready(@DestinationVariable String roomId,
                      @Payload Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                Map.of("type", "ready")
        );
    }

    // OFFER
    @MessageMapping("/room/{roomId}/offer")
    public void offer(@DestinationVariable String roomId,
                      @Payload Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                Map.of("type", "offer", "sdp", payload.get("sdp"))
        );
    }

    // ANSWER
    @MessageMapping("/room/{roomId}/answer")
    public void answer(@DestinationVariable String roomId,
                       @Payload Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                Map.of("type", "answer", "sdp", payload.get("sdp"))
        );
    }

    // ICE
    @MessageMapping("/room/{roomId}/ice")
    public void ice(@DestinationVariable String roomId,
                    @Payload Map<String, Object> payload) {

        messagingTemplate.convertAndSend(
                "/topic/room/" + roomId,
                Map.of("type", "ice", "candidate", payload.get("candidate"))
        );
    }
}
