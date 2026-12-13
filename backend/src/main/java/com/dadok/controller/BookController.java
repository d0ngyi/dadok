package com.dadok.controller;

import com.dadok.dto.BookResponseDTO;
import com.dadok.dto.BookSearchResponseDTO;
import com.dadok.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 책 API (모두 로그인 없이)
// 예전의 POST /api/books(책 직접 등록)는 지웠다.
// 이제 책은 리뷰·독서노트·책장에 추가할 때 BookService.registerBook() 으로 자동 등록된다.
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // GET /api/books/search?query= : 카카오 책 검색
    @GetMapping("/search")
    public List<BookSearchResponseDTO> searchBooks(@RequestParam String query) {
        return bookService.searchBooks(query);
    }

    // GET /api/books/{isbn} : 책 한 권 (책 상세 화면 새로고침용)
    @GetMapping("/{isbn}")
    public BookResponseDTO getBook(@PathVariable String isbn) {
        return bookService.getBook(isbn);
    }
}
