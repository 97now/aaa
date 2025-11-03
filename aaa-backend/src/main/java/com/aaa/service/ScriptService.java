package com.aaa.service;

import com.aaa.entity.Script;
import com.aaa.entity.User;
import com.aaa.repository.ScriptRepository;
import com.aaa.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ScriptService {

    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;

    public ScriptService(ScriptRepository scriptRepository, UserRepository userRepository) {
        this.scriptRepository = scriptRepository;
        this.userRepository = userRepository;
    }

    // 대본 등록
    public Script createScript(Long userId, Script script) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("유저를 찾을 수 없습니다."));
        script.setUser(user);
        return scriptRepository.save(script);
    }

    // 전체 대본 조회
    public List<Script> getAllScripts() {
        return scriptRepository.findAll();
    }
}
