package com.dadok.service;

import com.dadok.seed.DemoRetirement;

import com.dadok.dto.BookReviewsResponseDTO;
import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.dto.ReviewResponseDTO;
import com.dadok.dto.ReviewUpdateRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.Review;
import com.dadok.entity.User;
import com.dadok.repository.ReviewRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final BookService bookService;
    private final DemoRetirement demoRetirement;

    // userId: 지금 로그인한 회원의 번호 (Controller가 로그인 정보에서 꺼내서 넘겨줌)
    @Transactional
    public Review registerReview(Long userId, ReviewCreateRequestDTO dto) {
        validate(dto.oneLineReview(), dto.rating());
        if (dto.book() == null || dto.book().isbn() == null || dto.book().isbn().isBlank()) {
            throw new IllegalArgumentException("어떤 책의 리뷰인지 알 수 없어요.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Book book = bookService.registerBook(dto.book());

        // 한 사람당 한 책에 리뷰 하나 (409 Conflict)
        if (reviewRepository.existsByUserIdAndBookId(userId, book.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 이 책에 리뷰를 남겼어요. 기존 리뷰를 수정해 주세요.");
        }

        Review review = new Review(book, user, dto.oneLineReview().trim(), dto.rating(), blankToNull(dto.content()), dto.spoiler());

        Review saved = reviewRepository.save(review);
        demoRetirement.onReview(user); // 진짜 리뷰가 하나 늘면 예시 리뷰 하나를 숨긴다
        return saved;
    }

    // 리뷰 수정 (내 리뷰만)
    @Transactional
    public Review updateReview(Long userId, Long reviewId, ReviewUpdateRequestDTO dto) {
        validate(dto.oneLineReview(), dto.rating());
        Review review = findMyReview(userId, reviewId);
        review.update(dto.oneLineReview().trim(), dto.rating(), blankToNull(dto.content()), dto.spoiler());
        return review; // 변경 감지로 자동 UPDATE
    }

    // 리뷰 삭제 (내 리뷰만)
    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        reviewRepository.delete(findMyReview(userId, reviewId));
    }

    private Review findMyReview(Long userId, Long reviewId) {
        return reviewRepository.findById(reviewId)
                .filter(r -> r.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "리뷰를 찾을 수 없어요."));
    }

    // 서버에서도 입력값을 검사한다 (프론트 검사는 브라우저에서 우회할 수 있으므로)
    private void validate(String oneLineReview, int rating) {
        if (oneLineReview == null || oneLineReview.isBlank()) {
            throw new IllegalArgumentException("한 줄 평을 적어 주세요.");
        }
        if (oneLineReview.trim().length() > 100) {
            throw new IllegalArgumentException("한 줄 평은 100자까지 쓸 수 있어요.");
        }
        if (rating < 1 || rating > 10) {
            throw new IllegalArgumentException("별점은 0.5점에서 5점 사이로 골라 주세요.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    // 한 책의 리뷰 목록과 평균 별점
    public BookReviewsResponseDTO getBookReviews(String isbn) {
        List<Review> reviews = reviewRepository.findAllByBookIsbnAndHiddenFalseOrderByCreatedAtDesc(isbn);

        // DB 에는 1~10 으로 저장되어 있으니 평균을 내고 2로 나눠 5점 만점으로
        double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0) / 2.0;
        double rounded = Math.round(average * 10) / 10.0; // 소수 첫째 자리까지

        return new BookReviewsResponseDTO(
                isbn,
                rounded,
                reviews.size(),
                reviews.stream().map(ReviewResponseDTO::from).toList()
        );
    }

    // 최근 리뷰 30개 (스포일러 리뷰는 내용 대신 한 줄 평만 보이니 그대로 보내도 된다)
    public List<ReviewResponseDTO> getRecentReviews() {
        return reviewRepository.findTop30ByHiddenFalseOrderByCreatedAtDesc().stream()
                .map(ReviewResponseDTO::from)
                .toList();
    }
}
