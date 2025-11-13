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
            log.error("장르 목록 조회 실패, 더미 데이터 반환: ", e);
            // DB 연결 실패 시 더미 데이터 반환
            List<Genre> dummyGenres = new ArrayList<>();
            dummyGenres.add(createDummyGenre(1L, "코미디", "comedy"));
            dummyGenres.add(createDummyGenre(2L, "로맨스", "romance"));
            dummyGenres.add(createDummyGenre(3L, "드라마", "drama"));
            dummyGenres.add(createDummyGenre(4L, "스릴러", "thriller"));
            dummyGenres.add(createDummyGenre(5L, "누아르", "noir"));
            dummyGenres.add(createDummyGenre(6L, "액션", "action"));
            return ResponseEntity.ok(dummyGenres);
        }
    }
    
    private Genre createDummyGenre(Long id, String nameKo, String nameEn) {
        Genre genre = new Genre(nameKo, nameEn);
        try {
            java.lang.reflect.Field idField = Genre.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(genre, id);
        } catch (Exception e) {
            log.warn("더미 Genre ID 설정 실패", e);
        }
        return genre;
    }
}
