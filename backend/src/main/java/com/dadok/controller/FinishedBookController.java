package com.dadok.controller;

import com.dadok.dto.FinishedBookRequestDTO;
import com.dadok.dto.FinishedBookResponseDTO;
import com.dadok.service.ShelfBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 완독 API (/api/notes/** 라서 SecurityConfig 규칙대로 로그인 필요)
@RestController
@RequestMapping("/api/notes/finished")
@RequiredArgsConstructor
public class FinishedBookController {

    private final ShelfBookService shelfBookService; // 완독도 '내 책'의 한 상태

    // GET /api/notes/finished : 내가 완독한 책 목록
    @GetMapping
    public List<FinishedBookResponseDTO> getMyFinishedBooks(@AuthenticationPrincipal OAuth2User principal) {
        return shelfBookService.findMyFinished(userId(principal)).stream()
                .map(FinishedBookResponseDTO::from)
                .toList();
    }

    // POST /api/notes/finished : 완독 처리 { isbn, bookTitle, finishedDate }
    @PostMapping
    public FinishedBookResponseDTO markFinished(@AuthenticationPrincipal OAuth2User principal,
                                                @RequestBody FinishedBookRequestDTO requestDTO) {
        return FinishedBookResponseDTO.from(shelfBookService.markFinished(
                userId(principal), requestDTO.isbn(), requestDTO.bookTitle(), requestDTO.finishedDate()));
    }

    // DELETE /api/notes/finished/{id} : 완독 취소
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        shelfBookService.cancelFinished(userId(principal), id);
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
