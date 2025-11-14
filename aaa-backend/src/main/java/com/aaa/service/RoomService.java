package com.aaa.service;

import com.aaa.entity.Room;
import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.RoomRepository;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;

    public RoomService(RoomRepository roomRepository, ScriptRepository scriptRepository, UserRepository userRepository) {
        this.roomRepository = roomRepository;
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
    }

    // 방 생성
    public Room createRoom(Long scriptId, Long hostId) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new RuntimeException("대본을 찾을 수 없습니다."));
        User host = userRepository.findById(hostId)
                .orElseThrow(() -> new RuntimeException("호스트 유저를 찾을 수 없습니다."));

        Room room = new Room();
        room.setScript(script);
        room.setHost(host);
        return roomRepository.save(room);
    }

    // 전체 방 목록 조회
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // 방 상세 조회
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));
    }

    // ⭐ WebRTC 방 상태 변경
    public Room updateRoomStatus(Long id, String status) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));

        room.setStatus(status); // waiting / active / closed
        return roomRepository.save(room);
    }
}
