package com.dadok.service;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.QuoteRequestDTO;
import com.dadok.entity.Book;
import com.dadok.entity.Quote;
import com.dadok.entity.User;
import com.dadok.repository.QuoteRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// 문장 수집 서비스 단위 테스트 (DB 없이 Mockito 로 가짜 저장소를 쓴다)
@ExtendWith(MockitoExtension.class)
class QuoteServiceUnitTest {

    @Mock QuoteRepository quoteRepository;
    @Mock UserRepository userRepository;
    @Mock BookService bookService;

    @InjectMocks
    QuoteService quoteService;

    private final BookCreateRequestDTO bookDto = new BookCreateRequestDTO(
            "소년이 온다", "한강", "TEST-ISBN-0001", "창비", LocalDate.of(2014, 5, 19), "소개", null);

    @Test
    void 문장이_비어_있으면_저장하지_않는다() {
        QuoteRequestDTO dto = new QuoteRequestDTO(bookDto, null, "   ", 10);

        assertThatThrownBy(() -> quoteService.addQuote(1L, dto))
                .isInstanceOf(IllegalArgumentException.class);
        verify(quoteRepository, never()).save(any());
    }

    @Test
    void 문장이_너무_길면_저장하지_않는다() {
        QuoteRequestDTO dto = new QuoteRequestDTO(bookDto, null, "가".repeat(Quote.MAX_LENGTH + 1), null);

        assertThatThrownBy(() -> quoteService.addQuote(1L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.valueOf(Quote.MAX_LENGTH));
        verify(quoteRepository, never()).save(any());
    }

    @Test
    void 검색한_책이면_책과_연결해서_저장한다() {
        User user = new User(-100L, "테스터");
        Book book = new Book("소년이 온다", "한강", "TEST-ISBN-0001", "창비", LocalDate.of(2014, 5, 19), "소개", null);
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(bookService.registerBook(bookDto)).willReturn(book);
        given(quoteRepository.save(any(Quote.class))).willAnswer(inv -> inv.getArgument(0));

        Quote saved = quoteService.addQuote(1L, new QuoteRequestDTO(bookDto, null, "  너는 내 첫 문장이야.  ", 42));

        assertThat(saved.getBook()).isSameAs(book);
        assertThat(saved.getBookTitle()).isEqualTo("소년이 온다");
        assertThat(saved.getContent()).isEqualTo("너는 내 첫 문장이야."); // 앞뒤 공백은 지운다
        assertThat(saved.getPage()).isEqualTo(42);
    }

    @Test
    void 남의_문장은_지울_수_없다() {
        User owner = new User(-200L, "주인");
        ReflectionTestUtils.setField(owner, "id", 2L);
        Quote quote = new Quote(owner, null, "직접 적은 책", "문장", null);
        given(quoteRepository.findById(5L)).willReturn(Optional.of(quote));

        assertThatThrownBy(() -> quoteService.deleteQuote(1L, 5L))
                .isInstanceOf(ResponseStatusException.class);
        verify(quoteRepository, never()).delete(any());
    }
}
