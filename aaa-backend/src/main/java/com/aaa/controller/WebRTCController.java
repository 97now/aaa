package com.aaa.controller;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class WebRTCController {

    @MessageMapping("/room/{roomId}/offer")
    @SendTo("/topic/room/{roomId}")
    public Map<String, Object> handleOffer(@DestinationVariable String roomId, Map<String, Object> offer) {
        offer.put("type", "offer");
        return offer;
    }

    @MessageMapping("/room/{roomId}/answer")
    @SendTo("/topic/room/{roomId}")
    public Map<String, Object> handleAnswer(@DestinationVariable String roomId, Map<String, Object> answer) {
        answer.put("type", "answer");
        return answer;
    }

    @MessageMapping("/room/{roomId}/ice")
    @SendTo("/topic/room/{roomId}")
    public Map<String, Object> handleIceCandidate(@DestinationVariable String roomId, Map<String, Object> ice) {
        ice.put("type", "ice");
        return ice;
    }
}
