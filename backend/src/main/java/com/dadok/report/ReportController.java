package com.dadok.report;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

// 신고 (로그인 필요)
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // POST /api/reports : { targetType, targetId, reason }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void report(@AuthenticationPrincipal OAuth2User principal, @RequestBody ReportRequestDTO dto) {
        reportService.report(((Number) principal.getAttribute("userId")).longValue(), dto);
    }
}
