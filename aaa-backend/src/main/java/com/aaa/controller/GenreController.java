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
        try {
            log.info("장르 목록 조회 시작");
            List<Genre> genres = genreRepository.findAll();
            log.info("장르 목록 조회 성공: {} 개", genres.size());
            return ResponseEntity.ok(genres);
        } catch (Exception e) {
            log.error("장르 목록 조회 실패, 빈 리스트 반환: ", e);
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
}
