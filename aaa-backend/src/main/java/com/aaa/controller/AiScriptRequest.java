package com.aaa.dto;

public record AiScriptRequest(
        Long userId,
        String genre,
        String situation,
        String emotion,
        int length
) {}
