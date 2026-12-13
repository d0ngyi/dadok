package com.dadok.service;

import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.Review;
import com.dadok.entity.User;
import com.dadok.repository.ReviewRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    // userId: 지금 로그인한 회원의 번호 (Controller가 로그인 정보에서 꺼내서 넘겨줌)
    @Transactional
    public Review registerReview(Long userId, ReviewCreateRequestDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다. id=" + userId));

        Book book = bookService.registerBook(dto.book());

        Review review = new Review(book, user, dto.oneLineReview(), dto.rating(), dto.content(), dto.spoiler());

        return reviewRepository.save(review);
    }
}
