package com.dadok.repository;

import com.dadok.entity.Book;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class BookRepositoryTest {

    @Autowired
    BookRepository bookRepository;

    @Test
    void 책을_저장하고_찾는다(){
        Book book = new Book("채식주의자", "한강", "123123123123");

        bookRepository.save(book);

        Optional<Book> found = bookRepository.findByIsbn("123123123123");

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("채식주의자");
    }

    @Test
    void 책이_존재하는지(){
        Book book = new Book("채식주의자", "한강", "123123123123");

        bookRepository.save(book);

        boolean bookExistance = bookRepository.existsByIsbn("123123123123");

        assertThat(bookExistance).isEqualTo(true);
    }
}
