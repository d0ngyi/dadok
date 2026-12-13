package com.dadok.controller;

import com.dadok.dto.ReadingGoalRequestDTO;
import com.dadok.dto.ReadingStatsResponseDTO;
import com.dadok.service.ReadingStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

// 독서 통계 / 연간 목표 (로그인 필요)
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class ReadingStatsController {

    private final ReadingStatsService readingStatsService;

    // GET /api/stats?year=2026 (year 생략하면 올해)
    @GetMapping
    public ReadingStatsResponseDTO getStats(@AuthenticationPrincipal OAuth2User principal,
                                            @RequestParam(required = false) Integer year) {
        int targetYear = year != null ? year : LocalDate.now().getYear();
        return readingStatsService.getStats(userId(principal), targetYear);
    }

    // PUT /api/stats/goal : { year, targetBooks } → 바뀐 통계를 돌려준다
    @PutMapping("/goal")
    public ReadingStatsResponseDTO setGoal(@AuthenticationPrincipal OAuth2User principal,
                                           @RequestBody ReadingGoalRequestDTO requestDTO) {
        readingStatsService.setGoal(userId(principal), requestDTO.year(), requestDTO.targetBooks());
        return readingStatsService.getStats(userId(principal), requestDTO.year());
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
