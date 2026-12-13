package com.dadok.controller;

import com.dadok.dto.ShelfBookRequestDTO;
import com.dadok.dto.ShelfBookResponseDTO;
import com.dadok.service.ShelfBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 내 책장 (로그인 필요)
@RestController
@RequestMapping("/api/shelf")
@RequiredArgsConstructor
public class ShelfBookController {

    private final ShelfBookService shelfBookService;

    // GET /api/shelf
    @GetMapping
    public List<ShelfBookResponseDTO> getMyShelf(@AuthenticationPrincipal OAuth2User principal) {
        return shelfBookService.findMyShelf(userId(principal)).stream()
                .map(ShelfBookResponseDTO::from)
                .toList();
    }

    // POST /api/shelf : { book: {...} 또는 null, bookTitle }
    @PostMapping
    public ShelfBookResponseDTO addBook(@AuthenticationPrincipal OAuth2User principal,
                                        @RequestBody ShelfBookRequestDTO requestDTO) {
        return ShelfBookResponseDTO.from(shelfBookService.addBook(userId(principal), requestDTO));
    }

    // DELETE /api/shelf/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBook(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        shelfBookService.removeBook(userId(principal), id);
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
