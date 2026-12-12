package com.dadok.config;

import com.dadok.security.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 지금은 Postman으로 테스트하는 API 서버라 CSRF 보호는 끈다. (프론트 붙일 때 다시 검토)
                .csrf(csrf -> csrf.disable())

                // 어떤 주소를 누가 쓸 수 있는지
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/reviews/**").authenticated() // 리뷰 작성: 로그인 필요
                        .requestMatchers("/api/users/me").authenticated()                     // 내 정보: 로그인 필요
                        .anyRequest().permitAll()                                             // 나머지(검색 등): 누구나
                )

                // 카카오 로그인 설정
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .defaultSuccessUrl("/api/users/me", true) // 로그인 성공하면 내 정보로 이동
                )

                // 로그인 안 한 사람이 잠긴 API를 부르면 로그인 페이지로 보내지 말고 401만 돌려준다.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                );

        return http.build();
    }
}
