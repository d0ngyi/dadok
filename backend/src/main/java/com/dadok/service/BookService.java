package com.dadok.service;

import com.dadok.client.KakaoBookClient;
import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.BookSearchResponseDTO;
import com.dadok.dto.KakaoBookResponseDTO;
import com.dadok.entity.Book;
import com.dadok.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final KakaoBookClient kakaoBookClient;

    @Transactional
    public Book registerBook(String title, String author, String isbn, String publisher, LocalDate publishedDate, String description, String thumbnailUrl){

//        Optional<Book> foundBook = bookRepository.findByIsbn(isbn);

//        if(foundBook.isEmpty()){
//            Book book = new Book(title, author, isbn);
//            return bookRepository.save(book);
//        }
//        else{
//            return foundBook.get();
//        }

        return bookRepository.findByIsbn(isbn).orElseGet(() -> bookRepository.save(new Book(title, author, isbn, publisher,publishedDate,description, thumbnailUrl)));
    }

    public List<BookSearchResponseDTO> searchBooks(String query) {
        KakaoBookResponseDTO response = kakaoBookClient.search(query);
        return response.documents().stream()
                .map(BookSearchResponseDTO::from)
                .toList();
    }

    @Transactional
    public Book registerBook(BookCreateRequestDTO dto){
        return registerBook(dto.title(), dto.author(), dto.isbn(), dto.publisher(), dto.publishedDate(), dto.description(), dto.thumbnailUrl());
    }
}
