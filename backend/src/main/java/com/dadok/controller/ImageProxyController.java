package com.dadok.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Duration;

// 공유 카드용 책 표지 프록시
// 브라우저 canvas 에 다른 사이트(카카오) 이미지를 그리면 보안 정책(CORS) 때문에 PNG 로 저장할 수 없다.
// 그래서 우리 서버가 대신 받아서 같은 주소(/api/images)로 내려준다.
@RestController
@RequestMapping("/api/images")
public class ImageProxyController {

    private final RestClient restClient = RestClient.create();

    @GetMapping
    public ResponseEntity<byte[]> proxy(@RequestParam String url) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미지 주소 형식이 올바르지 않아요.");
        }

        // 아무 주소나 받아 주면 우리 서버가 악용될 수 있으므로(SSRF) 카카오·다음 이미지 서버만 허용
        String host = uri.getHost();
        boolean allowed = ("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))
                && host != null && (host.endsWith(".kakaocdn.net") || host.endsWith(".daumcdn.net")); // 원본 표지는 daumcdn
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "허용되지 않은 이미지 주소예요.");
        }

        // 카카오 이미지 서버가 응답하지 않거나 이미지가 없으면 500 대신 502 로 알려 준다
        // (프론트 공유 카드는 표지 없이도 그려지게 되어 있다)
        ResponseEntity<byte[]> response;
        try {
            response = restClient.get().uri(uri).retrieve().toEntity(byte[].class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "표지 이미지를 가져오지 못했어요.");
        }
        MediaType type = response.getHeaders().getContentType();

        return ResponseEntity.ok()
                .contentType(type != null ? type : MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)))
                .body(response.getBody());
    }
}
