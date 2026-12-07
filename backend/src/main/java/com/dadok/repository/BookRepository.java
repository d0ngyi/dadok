package com.dadok.repository;

import com.dadok.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String Isbn);
    boolean existsByIsbn(String Isbn);
}
