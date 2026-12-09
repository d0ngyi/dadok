package com.dadok;

import com.dadok.client.KakaoBookClient;
import com.dadok.dto.KakaoBookResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class KakaoBookClientTest {

    @Autowired
    KakaoBookClient kakaoBookClient;

    @Test
    void 카카오에서_책_검색(){
        KakaoBookResponseDTO responseDTO = kakaoBookClient.search("채식주의자");
        KakaoBookResponseDTO.Document first = responseDTO.documents().get(0);
        System.out.println(first);

        assertThat(first.authors()).contains("한강");

    }
}
