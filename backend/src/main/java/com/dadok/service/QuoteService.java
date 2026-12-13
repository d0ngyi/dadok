package com.dadok.service;

import com.dadok.dto.QuoteRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.Quote;
import com.dadok.entity.User;
import com.dadok.repository.QuoteRepository;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final UserRepository userRepository;
    private final BookService bookService;

    // isbn 이 있으면 그 책의 문장만, 없으면 전부
    public List<Quote> findMyQuotes(Long userId, String isbn) {
        if (isbn != null && !isbn.isBlank()) {
            return quoteRepository.findAllByUserIdAndBookIsbnOrderByCreatedAtDescIdDesc(userId, isbn);
        }
        return quoteRepository.findAllByUserIdOrderByCreatedAtDescIdDesc(userId);
    }

    @Transactional
    public Quote addQuote(Long userId, QuoteRequestDTO dto) {
        // 1. 내용 검사 (잘못된 값은 400 → GlobalExceptionHandler 가 message 를 그대로 내려준다)
        String content = dto.content() == null ? "" : dto.content().strip();
        if (content.isEmpty()) {
            throw new IllegalArgumentException("모을 문장을 적어 주세요.");
        }
        if (content.length() > Quote.MAX_LENGTH) {
            throw new IllegalArgumentException("문장은 " + Quote.MAX_LENGTH + "자까지 저장할 수 있어요.");
        }
        if (dto.page() != null && dto.page() < 0) {
            throw new IllegalArgumentException("페이지는 0 이상이어야 해요.");
        }

        // 2. 책: 검색으로 고른 책이면 Book 으로 저장(이미 있으면 재사용), 아니면 이름만
        Book book = null;
        String title = dto.bookTitle();
        if (dto.book() != null && dto.book().isbn() != null && !dto.book().isbn().isBlank()) {
            book = bookService.registerBook(dto.book());
            title = book.getTitle();
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("어떤 책의 문장인지 골라 주세요.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return quoteRepository.save(new Quote(user, book, title.trim(), content, dto.page()));
    }

    @Transactional
    public void deleteQuote(Long userId, Long id) {
        Quote quote = quoteRepository.findById(id)
                .filter(q -> q.getUser().getId().equals(userId)) // 남의 문장은 없는 것처럼
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "문장을 찾을 수 없어요."));
        quoteRepository.delete(quote);
    }
}
