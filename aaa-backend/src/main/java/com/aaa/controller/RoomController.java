package com.aaa.controller;

import com.aaa.entity.Room;
import com.aaa.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    // 방 생성
    @PostMapping
    public Room createRoom(@RequestParam Long scriptId,
                           @RequestParam Long hostId) {
        return roomService.createRoom(scriptId, hostId);
    }

    // 방 목록 조회
    @GetMapping
    public List<Room> getAllRooms() {
        return roomService.getAllRooms();
    }

    // 방 상세 조회
    @GetMapping("/{id}")
    public Room getRoomById(@PathVariable Long id) {
        return roomService.getRoomById(id);
    }

    // ⭐ 연습 상태 변경
    @PutMapping("/{id}/status")
    public Room updateStatus(@PathVariable Long id, @RequestBody Room req) {
        return roomService.updateStatus(id, req.getStatus());
    }

    // ⭐ 방 입장 (1:1 방 제한)
    @PutMapping("/{id}/enter")
    public Room enterRoom(@PathVariable Long id) {
        return roomService.enterRoom(id);
    }

    // ⭐ 방 퇴장
    @PutMapping("/{id}/leave")
    public Room leaveRoom(@PathVariable Long id) {
        return roomService.leaveRoom(id);
    }
}
