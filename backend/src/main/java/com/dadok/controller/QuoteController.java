package com.dadok.controller;

import com.dadok.dto.QuoteRequestDTO;
import com.dadok.dto.QuoteResponseDTO;
import com.dadok.service.QuoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 문장 수집 (로그인 필요)
@RestController
@RequestMapping("/api/quotes")
@RequiredArgsConstructor
public class QuoteController {

    private final QuoteService quoteService;

    // GET /api/quotes            : 내가 모은 문장 전체
    // GET /api/quotes?isbn=...   : 그 책의 문장만
    @GetMapping
    public List<QuoteResponseDTO> getMyQuotes(@AuthenticationPrincipal OAuth2User principal,
                                              @RequestParam(required = false) String isbn) {
        return quoteService.findMyQuotes(userId(principal), isbn).stream()
                .map(QuoteResponseDTO::from)
                .toList();
    }

    // POST /api/quotes : { book: {...} 또는 null, bookTitle, content, page }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteResponseDTO addQuote(@AuthenticationPrincipal OAuth2User principal,
                                     @RequestBody QuoteRequestDTO requestDTO) {
        return QuoteResponseDTO.from(quoteService.addQuote(userId(principal), requestDTO));
    }

    // DELETE /api/quotes/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuote(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        quoteService.deleteQuote(userId(principal), id);
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
