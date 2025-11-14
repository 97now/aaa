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
                .orElseThrow(() -> new RuntimeException("호스트를 찾을 수 없습니다."));

        Room room = new Room();
        room.setScript(script);
        room.setHost(host);
        room.setParticipantCount(0);      // 필드명 일치
        room.setStatus("waiting");

        return roomRepository.save(room);
    }

    // ----------------------------------------
    // 방 목록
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
        Room room = getRoomById(roomId);
        room.setStatus(status);
        return roomRepository.save(room);
    }

    // ----------------------------------------
    // 입장 (1:1 제한)
    // ----------------------------------------
    public Room enterRoom(Long roomId) {
        Room room = getRoomById(roomId);

        int count = room.getParticipantCount();

        if (count >= 2) {
            throw new RuntimeException("이 방은 이미 2명으로 가득 찼습니다.");
        }

        room.setParticipantCount(count + 1);

        if (room.getParticipantCount() == 2) {
            room.setStatus("active");
        }

        return roomRepository.save(room);
    }

    // ----------------------------------------
    // 퇴장
    // ----------------------------------------
    public Room leaveRoom(Long roomId) {
        Room room = getRoomById(roomId);

        int count = room.getParticipantCount();
        if (count > 0) count -= 1;

        room.setParticipantCount(count);

        if (count == 0) {
            room.setStatus("waiting");
        }

        return roomRepository.save(room);
    }
}



//롤백용주석