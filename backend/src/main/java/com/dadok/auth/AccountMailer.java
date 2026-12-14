package com.dadok.auth;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * 계정 메일 보내기 (이메일 인증, 비밀번호 재설정)
 *
 * - 개발 모드: spring.mail.host 를 설정하지 않으면 메일 대신 서버 로그에 링크를 찍는다.
 *   → 내 컴퓨터에서 메일 서비스 없이도 로그의 링크를 눌러 확인할 수 있다.
 * - 배포: MAIL_HOST, MAIL_USERNAME, MAIL_PASSWORD 환경 변수를 넣으면 진짜 메일이 나간다 (DEPLOY.md 참고)
 */
@Slf4j
@Component
public class AccountMailer {

    private final ObjectProvider<JavaMailSender> mailSender; // 메일 설정이 없으면 비어 있다
    private final String publicUrl;
    private final String from;

    public AccountMailer(ObjectProvider<JavaMailSender> mailSender,
                         @Value("${app.public-url:http://localhost:5173}") String publicUrl,
                         @Value("${app.mail-from:${spring.mail.username:no-reply@dadok.local}}") String from) {
        this.mailSender = mailSender;
        this.publicUrl = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
        this.from = from;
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
}
