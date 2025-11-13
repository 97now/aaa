package com.aaa.controller;

import com.aaa.entity.Genre;
import com.aaa.repository.GenreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/genres")
@CrossOrigin(origins = "*")
public class GenreController {

    private static final Logger log = LoggerFactory.getLogger(GenreController.class);
    private final GenreRepository genreRepository;

    public GenreController(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @GetMapping
    public ResponseEntity<List<Genre>> getAllGenres() {
        log.info("✅ 장르 목록 조회 API 호출");
        try {
            List<Genre> genres = genreRepository.findAll();
            log.info("✅ 장르 조회 성공: {} 개", genres.size());
            
            if (genres.isEmpty()) {
                log.warn("⚠️ DB에 장르 데이터가 없습니다!");
            }
            
            return ResponseEntity.ok(genres);
        } catch (Exception e) {
            log.error("❌ 장르 조회 중 오류 발생: {}", e.getMessage(), e);
            throw e;
        }
    }
}
