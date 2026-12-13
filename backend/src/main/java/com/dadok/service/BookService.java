package com.dadok.service;

import com.dadok.client.KakaoBookClient;
import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.BookResponseDTO;
import com.dadok.dto.BookSearchResponseDTO;
import com.dadok.dto.KakaoBookResponseDTO;
import com.dadok.entity.Book;
import com.dadok.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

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
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("검색어를 입력해 주세요.");
        }
        KakaoBookResponseDTO response;
        try {
            response = kakaoBookClient.search(query);
        } catch (RestClientException e) {
            // 카카오 서버 문제는 우리 서버 잘못(500)이 아니라 "바깥 서버 문제(502)"로 알려준다
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "책 검색 서버에 연결하지 못했어요. 잠시 후 다시 시도해 주세요.");
        }
        return response.documents().stream()
                .map(BookSearchResponseDTO::from)
                .toList();
    }

    // ISBN 으로 책 한 권 조회: 우리 DB 에 있으면 DB 에서, 없으면 카카오에서 찾아본다
    // (책 상세 화면을 새로고침하거나 링크로 바로 들어왔을 때 사용)
    public BookResponseDTO getBook(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .map(BookResponseDTO::from)
                .orElseGet(() -> searchBooks(isbn).stream()
                        .filter(b -> isbn.equals(b.isbn()))
                        .findFirst()
                        .map(b -> new BookResponseDTO(null, b.title(), b.author(), b.isbn(), b.publisher(),
                                b.publishedDate(), b.description(), b.thumbnailUrl()))
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "책을 찾을 수 없어요.")));
    }

    @Transactional
    public Book registerBook(BookCreateRequestDTO dto){
        return registerBook(dto.title(), dto.author(), dto.isbn(), dto.publisher(), dto.publishedDate(), dto.description(), dto.thumbnailUrl());
    }
}
