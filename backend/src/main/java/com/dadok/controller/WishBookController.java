package com.dadok.controller;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.WishBookResponseDTO;
import com.dadok.service.ShelfBookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 읽고 싶은 책 (로그인 필요)
@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishBookController {

    private final ShelfBookService shelfBookService; // 읽고 싶은 책도 '내 책'의 한 상태

    // GET /api/wishlist
    @GetMapping
    public List<WishBookResponseDTO> getMyWishes(@AuthenticationPrincipal OAuth2User principal) {
        return shelfBookService.findMyWishes(userId(principal)).stream()
                .map(WishBookResponseDTO::from)
                .toList();
    }

    // POST /api/wishlist : 검색에서 고른 책 정보 (BookCreateRequestDTO 그대로)
    @PostMapping
    public WishBookResponseDTO addWish(@AuthenticationPrincipal OAuth2User principal,
                                       @RequestBody BookCreateRequestDTO bookDto) {
        return WishBookResponseDTO.from(shelfBookService.addWish(userId(principal), bookDto));
    }

    // DELETE /api/wishlist/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeWish(@AuthenticationPrincipal OAuth2User principal, @PathVariable Long id) {
        shelfBookService.removeWish(userId(principal), id);
    }

    private Long userId(OAuth2User principal) {
        return ((Number) principal.getAttribute("userId")).longValue();
    }
}
