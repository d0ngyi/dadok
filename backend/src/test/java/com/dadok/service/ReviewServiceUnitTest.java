package com.dadok.service;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.User;
import com.dadok.repository.ReviewRepository;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReviewServiceUnitTest {

    @Mock ReviewRepository reviewRepository;
    @Mock UserRepository userRepository;
    @Mock BookService bookService;

    @InjectMocks
    ReviewService reviewService;

    private final BookCreateRequestDTO bookDto = new BookCreateRequestDTO(
            "소년이 온다", "한강", "TEST-ISBN-0001", "창비", LocalDate.of(2014, 5, 19), "소개", null);

    @Test
    void 같은_책에_리뷰를_두_번_쓰면_409() {
        User user = new User(-100L, "테스터");
        Book book = new Book("소년이 온다", "한강", "TEST-ISBN-0001", "창비", LocalDate.of(2014, 5, 19), "소개", null);
        ReflectionTestUtils.setField(book, "id", 10L); // DB 없이 id 를 직접 넣어 준다

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(bookService.registerBook(bookDto)).willReturn(book);
        given(reviewRepository.existsByUserIdAndBookId(1L, 10L)).willReturn(true);

        ReviewCreateRequestDTO dto = new ReviewCreateRequestDTO(bookDto, "좋았다", 8, null, false);

        assertThatThrownBy(() -> reviewService.registerReview(1L, dto))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("이미");
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void 별점이_범위를_벗어나면_저장하지_않는다() {
        ReviewCreateRequestDTO dto = new ReviewCreateRequestDTO(bookDto, "좋았다", 11, null, false);

        assertThatThrownBy(() -> reviewService.registerReview(1L, dto))
                .isInstanceOf(IllegalArgumentException.class);
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void 한줄평이_비어_있으면_저장하지_않는다() {
        ReviewCreateRequestDTO dto = new ReviewCreateRequestDTO(bookDto, "  ", 8, null, false);

        assertThatThrownBy(() -> reviewService.registerReview(1L, dto))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
