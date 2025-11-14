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

    public RoomService(RoomRepository roomRepository,
                       ScriptRepository scriptRepository,
                       UserRepository userRepository) {
        this.roomRepository = roomRepository;
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
    }

    // ----------------------------------------
    // 방 생성
    // ----------------------------------------
    public Room createRoom(Long scriptId, Long hostId) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new RuntimeException("대본을 찾을 수 없습니다."));
        User host = userRepository.findById(hostId)
                .orElseThrow(() -> new RuntimeException("호스트 유저를 찾을 수 없습니다."));

        Room room = new Room();
        room.setScript(script);
        room.setHost(host);
        room.setParticipants(0);        // 초기 0명
        room.setStatus("waiting");      // 초기 상태

        return roomRepository.save(room);
    }

    // ----------------------------------------
    // 전체 목록 조회
    // ----------------------------------------
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // ----------------------------------------
    // 상세 조회
    // ----------------------------------------
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));
    }

    // ----------------------------------------
    // 상태 변경
    // ----------------------------------------
    public Room updateStatus(Long roomId, String status) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));

        room.setStatus(status);
        return roomRepository.save(room);
    }

    // ----------------------------------------
    // 방 입장 (1:1 방 제한)
    // ----------------------------------------
    public Room enterRoom(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));

        if (room.getParticipants() >= 2) {
            throw new RuntimeException("이미 2명이 참여 중입니다.");
        }

        room.setParticipants(room.getParticipants() + 1);

        // 2명 입장 → active 상태로 자동 변경
        if (room.getParticipants() == 2) {
            room.setStatus("active");
        }

        return roomRepository.save(room);
    }

    // ----------------------------------------
    // 방 퇴장
    // ----------------------------------------
    public Room leaveRoom(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));

        int p = room.getParticipants();
        if (p > 0) p -= 1;

        room.setParticipants(p);

        // 모두 나가면 waiting 상태로 돌아감
        if (p == 0) {
            room.setStatus("waiting");
        }

        return roomRepository.save(room);
    }
}



//롤백용주석
