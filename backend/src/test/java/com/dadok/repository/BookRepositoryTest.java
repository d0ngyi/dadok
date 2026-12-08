package com.dadok.repository;

import com.dadok.entity.Book;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class BookRepositoryTest {

    @Autowired
    BookRepository bookRepository;

    @Test
    void 책을_저장하고_찾는다(){
        Book book = new Book("채식주의자", "한강", "TEST-ISBN-0001", "창비", LocalDate.of(2007, 10, 30), "테스트용 소개글", null);

        bookRepository.save(book);

        Optional<Book> found = bookRepository.findByIsbn("TEST-ISBN-0001");

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("채식주의자");
    }

    @Test
    void 책이_존재하는지(){
        Book book = new Book("채식주의자", "한강", "TEST-ISBN-0001", "창비", LocalDate.of(2007, 10, 30), "테스트용 소개글", null);

        bookRepository.save(book);

        boolean bookExistance = bookRepository.existsByIsbn("TEST-ISBN-0001");

        assertThat(bookExistance).isEqualTo(true);
    }
}
