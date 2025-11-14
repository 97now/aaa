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

    public Room createRoom(Long scriptId, Long hostId) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new RuntimeException("대본을 찾을 수 없습니다."));
        User host = userRepository.findById(hostId)
                .orElseThrow(() -> new RuntimeException("호스트를 찾을 수 없습니다."));

        Room room = new Room();
        room.setScript(script);
        room.setHost(host);
        room.setCurrentCount(0);

        return roomRepository.save(room);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("방을 찾을 수 없습니다."));
    }

    public Room updateRoomStatus(Long roomId, String status) {
        Room room = getRoomById(roomId);
        room.setStatus(status);
        return roomRepository.save(room);
    }

    public Room enterRoom(Long roomId) {
        Room room = getRoomById(roomId);

        if (room.getCurrentCount() >= 2) {
            throw new RuntimeException("이미 방이 꽉 찼습니다.");
        }

        room.setCurrentCount(room.getCurrentCount() + 1);
        return roomRepository.save(room);
    }

    public Room leaveRoom(Long roomId) {
        Room room = getRoomById(roomId);

        if (room.getCurrentCount() > 0) {
            room.setCurrentCount(room.getCurrentCount() - 1);
        }

        return roomRepository.save(room);
    }
}
