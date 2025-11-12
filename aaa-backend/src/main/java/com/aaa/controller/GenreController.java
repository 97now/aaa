package com.aaa.controller;

import com.aaa.entity.Genre;
import com.aaa.repository.GenreRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/gegnres")
@CrossOrigin(origins = "*")
public class GenreController {

    private final GenreRepository genreRepository;

    // 생성자 주입
    public GenreController(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    // 모든 장르 조회 (DB 기반)
    @GetMapping
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }
}
