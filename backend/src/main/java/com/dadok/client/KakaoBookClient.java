package com.dadok.client;

import com.dadok.dto.KakaoBookResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class KakaoBookClient {

    private final RestClient restClient;

    public KakaoBookClient(@Value("${kakao.api-key}") String apiKey){
        this.restClient = RestClient.builder().baseUrl("https://dapi.kakao.com")
                .defaultHeader("Authorization", "KakaoAK " + apiKey)
                .build();
    }
    public KakaoBookResponseDTO search(String query){
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v3/search/book")
                        .queryParam("query", query)
                        .build())
                .retrieve()
                .body(KakaoBookResponseDTO.class);
    }
}
