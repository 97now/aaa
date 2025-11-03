package com.aaa.controller;

import com.aaa.entity.Script;
import com.aaa.service.ScriptService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scripts")
@CrossOrigin(origins = "*")
public class ScriptController {

    private final ScriptService scriptService;

    public ScriptController(ScriptService scriptService) {
        this.scriptService = scriptService;
    }

    // 대본 등록
    @PostMapping
    public Script createScript(@RequestParam Long userId, @RequestBody Script script) {
        return scriptService.createScript(userId, script);
    }

    // 대본 전체 조회
    @GetMapping
    public List<Script> getAllScripts() {
        return scriptService.getAllScripts();
    }
}
