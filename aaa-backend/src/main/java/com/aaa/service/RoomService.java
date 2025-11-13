package com.aaa.service;

import com.aaa.entity.Room;
import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.RoomRepository;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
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
    @Transactional(readOnly = true)
    public List<Room> getAllRooms() {
        List<Room> rooms = roomRepository.findAll();
        // Lazy 로딩 강제 초기화
        rooms.forEach(room -> {
            if (room.getScript() != null) {
                room.getScript().getTitle();
            }
            if (room.getHost() != null) {
                room.getHost().getNickname();
            }
        });
        return rooms;
    }
}
