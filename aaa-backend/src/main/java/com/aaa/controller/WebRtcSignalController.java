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

    @MessageMapping("/room/{roomId}/offer")
    public void offer(@DestinationVariable String roomId, @Payload Map<String, Object> payload) {
        System.out.println("📤 Offer 전달: room=" + roomId);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, 
                Map.of("type", "offer", "sdp", payload.get("sdp")));
    }

    @MessageMapping("/room/{roomId}/answer")
    public void answer(@DestinationVariable String roomId, @Payload Map<String, Object> payload) {
        System.out.println("📤 Answer 전달: room=" + roomId);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, 
                Map.of("type", "answer", "sdp", payload.get("sdp")));
    }

    @MessageMapping("/room/{roomId}/ice")
    public void ice(@DestinationVariable String roomId, @Payload Map<String, Object> payload) {
        messagingTemplate.convertAndSend("/topic/room/" + roomId, 
                Map.of("type", "ice", "candidate", payload.get("candidate")));
    }

    @MessageMapping("/room/{roomId}/start")
    public void start(@DestinationVariable String roomId, @Payload Map<String, Object> payload) {
        System.out.println("📢 Host 시작 알림: room=" + roomId);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, 
                Map.of("type", "start"));
    }
}
