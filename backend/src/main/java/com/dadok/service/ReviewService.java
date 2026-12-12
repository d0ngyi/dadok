package com.dadok.service;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.Review;
import com.dadok.repository.BookRepository;
import com.dadok.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;

    public Review registerReview(ReviewCreateRequestDTO dto){
        Book book = bookService.registerBook(dto.book());

        Review review = new Review(book, dto.writer(), dto.oneLineReview(), dto.rating(), dto.content(), dto.spoiler());

        return reviewRepository.save(review);
    }
}
