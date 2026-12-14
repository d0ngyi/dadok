package com.dadok.service;

import com.dadok.dto.BookCreateRequestDTO;
import com.dadok.dto.ShelfBookRequestDTO;
import com.dadok.entity.*;
import com.dadok.repository.BookRepository;
import com.dadok.repository.ReadingNoteRepository;
import com.dadok.repository.ShelfBookRepository;
import com.dadok.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// '내 책' 상태 변화 테스트: 읽고 싶음 → 읽는 중 → 완독 이 한 줄 안에서 바뀌는지
@ExtendWith(MockitoExtension.class)
class ShelfBookServiceUnitTest {

    @Mock ShelfBookRepository shelfBookRepository;
    @Mock UserRepository userRepository;
    @Mock BookRepository bookRepository;
    @Mock BookService bookService;
    @Mock ReadingNoteRepository readingNoteRepository;

    @InjectMocks
    ShelfBookService shelfBookService;

    final User user = withId(new User(-1L, "테스터"), 1L);
    final Book book = new Book("소년이 온다", "한강", "ISBN-1", "창비", LocalDate.of(2014, 5, 19), "소개", null);
    final BookCreateRequestDTO bookDto = new BookCreateRequestDTO("소년이 온다", "한강", "ISBN-1", "창비", LocalDate.of(2014, 5, 19), "소개", null);

    @Test
    void 읽고_싶은_책을_책장에_꽂으면_같은_줄이_읽는_중으로_바뀐다() {
        ShelfBook wish = new ShelfBook(user, book, book.getTitle(), ShelfStatus.WISH);
        given(bookService.registerBook(bookDto)).willReturn(book);
        given(shelfBookRepository.findByUserIdAndBookIsbn(1L, "ISBN-1")).willReturn(Optional.of(wish));

        ShelfBook result = shelfBookService.addBook(1L, new ShelfBookRequestDTO(bookDto, null));

        assertThat(result).isSameAs(wish); // 새 줄을 만들지 않는다
        assertThat(result.getStatus()).isEqualTo(ShelfStatus.READING);
        verify(shelfBookRepository, never()).save(any());
    }

    @Test
    void 완독한_책을_읽고_싶은_책에_담아도_완독은_그대로() {
        ShelfBook done = new ShelfBook(user, book, book.getTitle(), ShelfStatus.READING);
        done.finish(LocalDate.of(2026, 12, 1));
        given(bookService.registerBook(bookDto)).willReturn(book);
        given(shelfBookRepository.findByUserIdAndBookIsbn(1L, "ISBN-1")).willReturn(Optional.of(done));

        assertThat(shelfBookService.addWish(1L, bookDto).getStatus()).isEqualTo(ShelfStatus.FINISHED);
    }

    @Test
    void 완독을_취소하면_읽는_중이_되고_노트의_완독_표시도_내려간다() {
        ShelfBook done = withId(new ShelfBook(user, book, book.getTitle(), ShelfStatus.READING), 7L);
        done.finish(LocalDate.of(2026, 12, 1));
        ReadingNote finishedNote = new ReadingNote(user, book, book.getTitle(), LocalDate.of(2026, 12, 1), 300, true, false, "다 읽음");
        given(shelfBookRepository.findById(7L)).willReturn(Optional.of(done));
        given(readingNoteRepository.findAllByUserIdOrderByReadDateDescIdDesc(1L)).willReturn(List.of(finishedNote));

        shelfBookService.cancelFinished(1L, 7L);

        assertThat(done.getStatus()).isEqualTo(ShelfStatus.READING);
        assertThat(done.getFinishedDate()).isNull();
        assertThat(finishedNote.isFinished()).isFalse();
    }

    @Test
    void 읽기_시작한_책은_읽고_싶은_책에서_뺄_수_없다() {
        ShelfBook reading = withId(new ShelfBook(user, book, book.getTitle(), ShelfStatus.READING), 7L);
        given(shelfBookRepository.findById(7L)).willReturn(Optional.of(reading));

        assertThatThrownBy(() -> shelfBookService.removeWish(1L, 7L)).isInstanceOf(ResponseStatusException.class);
        verify(shelfBookRepository, never()).delete(any());
    }

    private static <T> T withId(T entity, Long id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
