package com.dadok.config;

import com.dadok.security.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOAuth2UserService customOAuth2UserService;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            // 프론트엔드 주소. application.properties 에 app.frontend-url 이 없으면 기본값 사용
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl
    ) throws Exception {
        http
                // CSRF 보호: 다른 사이트가 내 로그인 쿠키를 이용해 몰래 POST 를 보내는 공격을 막는다.
                // 서버가 XSRF-TOKEN 쿠키에 토큰을 담아 주면, 프론트(api.js)는 POST/PUT/PATCH/DELETE 때
                // 그 값을 X-XSRF-TOKEN 헤더로 같이 보낸다. 다른 사이트는 우리 쿠키를 읽을 수 없어서 헤더를 못 만든다.
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository())
                        .csrfTokenRequestHandler(csrfRequestHandler()))

                // 어떤 주소를 누가 쓸 수 있는지
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/reviews/**").authenticated() // 리뷰 작성: 로그인 필요
                        .requestMatchers(HttpMethod.PUT, "/api/reviews/**").authenticated()  // 리뷰 수정: 로그인 필요
                        .requestMatchers(HttpMethod.DELETE, "/api/reviews/**").authenticated() // 리뷰 삭제: 로그인 필요
                        .requestMatchers("/api/users/me", "/api/users/me/**").authenticated()                     // 내 정보·비밀번호·탈퇴: 로그인 필요
                        .requestMatchers("/api/notes/**").authenticated()                     // 독서노트: 로그인 필요
                        .requestMatchers("/api/stats/**", "/api/stats").authenticated()       // 통계·목표: 로그인 필요
                        .requestMatchers("/api/wishlist/**", "/api/wishlist").authenticated() // 읽고 싶은 책: 로그인 필요
                        .requestMatchers("/api/shelf/**", "/api/shelf").authenticated()       // 내 책장: 로그인 필요
                        .requestMatchers("/api/quotes/**", "/api/quotes").authenticated()     // 문장 수집: 로그인 필요
                        .requestMatchers("/api/reports/**", "/api/reports").authenticated()   // 신고: 로그인 필요
                        .anyRequest().permitAll()                                             // 나머지(검색 등): 누구나
                )

                // 카카오 로그인 설정
                .oauth2Login(oauth -> oauth
                        // 로그인 화면은 React 가 그린다. (이걸 안 적으면 Spring 이 /login 에 자기 기본 화면을 띄워서
                        // 배포했을 때 우리 로그인 화면 대신 그게 보인다)
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .defaultSuccessUrl(frontendUrl + "/", true) // 로그인 성공하면 프론트 첫 화면으로 이동
                        .failureUrl(frontendUrl + "/login?error")    // 실패하면 로그인 화면에 안내 문구
                )

                // 로그아웃: POST /api/auth/logout → 세션을 지우고 200만 돌려준다 (화면 이동은 프론트가 처리)
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.OK))
                )

                // 로그인 안 한 사람이 잠긴 API를 부르면 로그인 페이지로 보내지 말고 401만 돌려준다.
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                );

        return http.build();
    }

    // 토큰을 쿠키에 저장. 프론트 JS 가 읽어야 하므로 HttpOnly 는 끈다
    private CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookiePath("/");
        return repository;
    }

    // 요청마다 토큰을 바로 만들어서 첫 응답부터 XSRF-TOKEN 쿠키가 내려가게 한다
    // (기본값은 "필요할 때까지 미루기"라서 쿠키가 늦게 생긴다)
    private CsrfTokenRequestAttributeHandler csrfRequestHandler() {
        CsrfTokenRequestAttributeHandler handler = new CsrfTokenRequestAttributeHandler();
        handler.setCsrfRequestAttributeName(null);
        return handler;
    }
}
