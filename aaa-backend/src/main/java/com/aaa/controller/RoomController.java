package com.aaa.controller;

import com.aaa.entity.Room;
import com.aaa.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private static final Logger log = LoggerFactory.getLogger(RoomController.class);
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // 방 생성
    @PostMapping
    public ResponseEntity<?> createRoom(@RequestParam Long scriptId, @RequestParam Long hostId) {
        try {
            Room room = roomService.createRoom(scriptId, hostId);
            return ResponseEntity.ok(room);
        } catch (Exception e) {
            log.error("방 생성 실패: ", e);
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // 방 목록 조회
    @GetMapping
    public ResponseEntity<?> getAllRooms() {
        try {
            log.info("방 목록 조회 시작");
            List<Room> rooms = roomService.getAllRooms();
            log.info("방 목록 조회 성공: {} 개", rooms.size());
            
            // DTO로 변환하여 순환 참조 방지
            List<Map<String, Object>> result = new ArrayList<>();
            for (Room room : rooms) {
                try {
                    Map<String, Object> roomData = new HashMap<>();
                    roomData.put("id", room.getId());
                    roomData.put("roomUuid", room.getRoomUuid());
                    roomData.put("status", room.getStatus());
                    
                    try {
                        if (room.getScript() != null) {
                            Map<String, Object> scriptData = new HashMap<>();
                            scriptData.put("id", room.getScript().getId());
                            scriptData.put("title", room.getScript().getTitle());
                            scriptData.put("content", room.getScript().getContent());
                            roomData.put("script", scriptData);
                        }
                    } catch (Exception e) {
                        log.warn("Script 정보 로드 실패", e);
                    }
                    
                    if (room.getHost() != null) {
                        Map<String, Object> hostData = new HashMap<>();
                        hostData.put("id", room.getHost().getId());
                        hostData.put("nickname", room.getHost().getNickname());
                        roomData.put("host", hostData);
                    }
                    
                    result.add(roomData);
                } catch (Exception e) {
                    log.error("방 변환 실패 (Room ID: {}): ", room.getId(), e);
                }
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("방 목록 조회 실패: ", e);
            return ResponseEntity.ok(List.of());
        }
    }
}
