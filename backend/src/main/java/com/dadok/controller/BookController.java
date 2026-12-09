package com.dadok.controller;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.BookResponseDTO;
import com.dadok.dto.BookSearchResponseDTO;
import com.dadok.entity.Book;
import com.dadok.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    public BookResponseDTO registerBook(@RequestBody BookCreateRequestDTO requestDTO){
        Book returnedBook = bookService.registerBook(requestDTO.title(), requestDTO.author(), requestDTO.isbn(), requestDTO.publisher(), requestDTO.publishedDate(), requestDTO.description(), requestDTO.thumbnailUrl());
        return BookResponseDTO.from(returnedBook);
    }

    @GetMapping("/search")
    public List<BookSearchResponseDTO> searchBooks(@RequestParam String query){
        return  bookService.searchBooks(query);
    }
}
