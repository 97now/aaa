package com.aaa.entity;

import lombok.Getter;

@Getter
public enum Genre {
    // 고정된 장르 목록을 정의합니다.
    COMEDY("코미디", "Comedy"),
    ROMANCE("로맨스", "Romance"),
    DRAMA("드라마", "Drama"),
    THRILLER("스릴러", "Thriller"),
    NOIR("누아르", "Noir"),
    ACTION("액션", "Action");

    private final String nameKo;
    private final String nameEn;

    Genre(String nameKo, String nameEn) {
        this.nameKo = nameKo;
        this.nameEn = nameEn;
    }
}
