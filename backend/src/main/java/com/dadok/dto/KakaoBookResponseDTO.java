package com.dadok.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record KakaoBookResponseDTO(Meta meta, List<Document> documents) {

    public record Meta(
            @JsonProperty("total_count") int totalCount,
            @JsonProperty("is_end") boolean isEnd
    ){}

    public record Document(
            String title,
            List<String> authors,
            String isbn,
            String publisher,
            String datetime,
            String contents,
            String thumbnail
    ){}
}
