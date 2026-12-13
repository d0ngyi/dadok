package com.dadok.dto;

// 프론트 → 서버 : 연간 목표 설정
public record ReadingGoalRequestDTO(int year, int targetBooks) {
}
