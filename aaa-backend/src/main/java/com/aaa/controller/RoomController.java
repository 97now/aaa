package com.aaa.controller;

import com.aaa.entity.Room;
import com.aaa.dto.RoomStatusRequest;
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
    public Room createRoom(@RequestParam Long scriptId, @RequestParam Long hostId) {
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

    // ⭐ 방 상태 변경 (waiting → active → closed)
    @PutMapping("/{id}/status")
    public Room updateRoomStatus(
            @PathVariable Long id,
            @RequestBody RoomStatusRequest request
    ) {
        return roomService.updateRoomStatus(id, request.status());
    }
}
