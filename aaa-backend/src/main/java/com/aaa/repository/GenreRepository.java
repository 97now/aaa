package com.aaa.repository;

import com.aaa.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findByNameEnIgnoreCase(String nameEn); // ✅ 영문명 기준 조회
}
