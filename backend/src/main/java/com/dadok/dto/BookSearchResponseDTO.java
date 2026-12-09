package com.dadok.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record BookSearchResponseDTO(String title, String author, String isbn, String publisher, LocalDate publishedDate, String description, String thumbnailUrl) {
    public static BookSearchResponseDTO from(KakaoBookResponseDTO.Document doc){
        return new BookSearchResponseDTO(doc.title(),
                addAuthor(doc.authors()),
                extractIsbn13(doc.isbn()),
                doc.publisher(),
                parseDate(doc.datetime()),
                doc.contents(),
                doc.thumbnail().isBlank() ? null : doc.thumbnail());
    }

    private static String extractIsbn13(String isbn){
        for(String part : isbn.split(" ")){
            if(part.length() == 13){
                return part;
            }
        }
        return isbn.trim();
    }

    private static  String addAuthor(List<String> authors){
        return String.join(", ", authors);
    }

    private static LocalDate parseDate(String datetime) {
        if (datetime == null || datetime.isBlank()) {
            return null;
        }
        return OffsetDateTime.parse(datetime).toLocalDate();
    }
}
