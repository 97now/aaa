package com.aaa.controller;

import com.aaa.entity.Script;
import com.aaa.repository.ScriptRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
@CrossOrigin(origins = "*")
public class LikeController {

    private final ScriptRepository scriptRepository;

    public LikeController(ScriptRepository scriptRepository) {
        this.scriptRepository = scriptRepository;
    }

    // 좋아요 +1
    @PostMapping
    public Script likeScript(@RequestParam Long scriptId) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new RuntimeException("해당 스크립트를 찾을 수 없습니다."));
        script.setLikeCount(script.getLikeCount() + 1);
        return scriptRepository.save(script);
    }
}
