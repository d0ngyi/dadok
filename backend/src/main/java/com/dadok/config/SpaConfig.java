package com.dadok.config;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * 배포용: React 화면을 Spring 이 같이 내려준다.
 *
 * - 배포할 때는 프론트를 빌드한 결과(dist)를 src/main/resources/static 에 넣어서 jar 하나로 만든다. (Dockerfile 참고)
 * - /assets/xxx.js 처럼 실제 파일이 있으면 그 파일을 준다.
 * - /notes, /users/3 처럼 React 가 처리하는 주소는 파일이 없으니 index.html 을 준다. (새로고침해도 404 가 안 나게)
 * - /api 와 카카오 로그인 주소는 건드리지 않는다.
 * - 개발 중(npm run dev)에는 static 폴더가 비어 있어서 아무 일도 안 한다.
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

    private static final Resource INDEX = new ClassPathResource("static/index.html");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (resourcePath.startsWith("api/") || resourcePath.startsWith("oauth2/")
                                || resourcePath.startsWith("login/oauth2/") || resourcePath.contains(".")) {
                            return null; // 없는 API·파일은 그대로 404
                        }
                        return INDEX.exists() ? INDEX : null;
                    }
                });
    }
}
