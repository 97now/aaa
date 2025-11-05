package com.aaa.dto;

import com.aaa.entity.Genre;

/**
 * AI 대본 생성을 위한 요청 데이터를 담는 DTO (Data Transfer Object)
 * Java 17의 record를 사용하여 불변 객체를 간결하게 표현합니다.
 */
public record AiScriptRequest(
        Long userId,
        Genre genre,
        String situation,
        String emotion, // '분위기'에 해당
        int length) {
}