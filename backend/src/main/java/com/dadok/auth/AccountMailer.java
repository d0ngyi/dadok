package com.dadok.auth;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 계정 메일 보내기 (이메일 인증, 비밀번호 재설정)
 *
 * 보내는 방법은 설정에 따라 아래 순서로 고른다.
 * 1) Brevo 웹 API : brevo.api-key (환경 변수 BREVO_API_KEY) 가 있으면.
 *    Railway 처럼 SMTP(587 포트)를 막아 둔 곳에서도 https 로 보내져서 배포할 때는 이걸 쓴다.
 * 2) SMTP (Gmail 등) : spring.mail.host 가 있으면. 내 컴퓨터에서 Gmail 앱 비밀번호로 쓸 때.
 * 3) 개발 모드 : 둘 다 없으면 메일 대신 서버 로그에 링크를 찍는다.
 * 자세한 설정은 DEPLOY.md 참고.
 */
@Slf4j
@Component
public class AccountMailer {

    private final ObjectProvider<JavaMailSender> mailSender; // 메일 설정이 없으면 비어 있다
    private final String publicUrl;
    private final String from;
    private final String brevoApiKey;
    private final RestClient brevo;

    public AccountMailer(ObjectProvider<JavaMailSender> mailSender,
                         @Value("${app.public-url:http://localhost:5173}") String publicUrl,
                         @Value("${app.mail-from:${spring.mail.username:no-reply@dadok.local}}") String from,
                         @Value("${brevo.api-key:}") String brevoApiKey,
                         @Value("${brevo.base-url:https://api.brevo.com/v3}") String brevoBaseUrl) {
        this.mailSender = mailSender;
        this.publicUrl = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        this.from = from;
        this.brevoApiKey = brevoApiKey == null ? "" : brevoApiKey.trim();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.brevo = RestClient.builder().baseUrl(brevoBaseUrl).requestFactory(new BufferingClientHttpRequestFactory(factory)).build();
    }

    public void sendVerification(String to, String nickname, String token) {
        String link = publicUrl + "/verify-email?token=" + token;
        send(to, "[다독다독] 이메일 주소를 인증해 주세요", """
                %s 님, 다독다독에 오신 걸 환영해요.

                아래 링크를 누르면 이메일 인증이 끝나요. (24시간 동안 쓸 수 있어요)
                %s

                직접 가입하지 않았다면 이 메일은 무시해 주세요.
                """.formatted(nickname, link), link);
    }

    public void sendPasswordReset(String to, String nickname, String token) {
        String link = publicUrl + "/reset-password?token=" + token;
        send(to, "[다독다독] 비밀번호 재설정 링크", """
                %s 님, 비밀번호를 다시 정할 수 있는 링크를 보내 드려요.

                아래 링크에서 새 비밀번호를 정해 주세요. (30분 동안 한 번만 쓸 수 있어요)
                %s

                직접 요청하지 않았다면 이 메일은 무시해 주세요. 비밀번호는 그대로예요.
                """.formatted(nickname, link), link);
    }

    private void send(String to, String subject, String body, String link) {
        if (!brevoApiKey.isEmpty()) {
            sendWithBrevo(to, subject, body);
            return;
        }
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("[메일 - 개발 모드] 받는 사람: {} / 제목: {} / 링크: {}", to, subject, link);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        try {
            sender.send(message);
        } catch (Exception e) {
            // 메일 서버 문제로 가입·요청 자체가 실패하지 않게 기록만 남긴다
            log.error("[메일] 보내지 못했어요. 받는 사람: {} / 이유: {}", to, e.getMessage());
        }
    }

    // Brevo 웹 API 로 보내기: POST https://api.brevo.com/v3/smtp/email
    // 보내는 주소(from)는 Brevo 에서 "Senders" 로 인증해 둔 주소여야 한다.
    private void sendWithBrevo(String to, String subject, String body) {
        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", "다독다독", "email", from),
                "to", List.of(Map.of("email", to)),
                "subject", subject,
                "textContent", body);
        try {
            brevo.post().uri("/smtp/email")
                    .header("api-key", brevoApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
            log.info("[메일] Brevo 로 보냈어요. 받는 사람: {} / 제목: {}", to, subject);
        } catch (Exception e) {
            log.error("[메일] Brevo 로 보내지 못했어요. 받는 사람: {} / 이유: {}", to, e.getMessage());
        }
    }
}
