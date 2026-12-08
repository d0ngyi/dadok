package com.dadok.service;

import com.dadok.entity.Book;
import com.dadok.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    @Transactional
    public Book registerBook(String title, String author, String isbn, String publisher, LocalDate publishedDate, String description, String thumbnailUrl){

//        Optional<Book> foundBook = bookRepository.findByIsbn(isbn);

//        if(foundBook.isEmpty()){
//            Book book = new Book(title, author, isbn);
//            return bookRepository.save(book);
//        }
//        else{
//            return foundBook.get();
//        }

        return bookRepository.findByIsbn(isbn).orElseGet(() -> bookRepository.save(new Book(title, author, isbn, publisher,publishedDate,description, thumbnailUrl)));
    }
}
