package com.dadok.service;

import com.dadok.entity.Book;
import com.dadok.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class BookServiceTest {

    @Autowired
    BookService bookService;

    @Autowired
    BookRepository bookRepository;

    @Test
    void 같은_isbn으로_두번_등록하면_책은_하나만_저장된다() {
        String isbn = "123123123123";

        Book first = bookService.registerBook("채식주의자,", "한강", isbn);
        Book second = bookService.registerBook("채식주의자,", "한강", isbn);

        assertThat(bookRepository.count()).isEqualTo(1);

        assertThat(first.getId()).isEqualTo(second.getId());
    }
}
