package com.dadok.security;

import com.dadok.entity.User;
import com.dadok.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 카카오 로그인이 끝나면 Spring Security가 이 클래스의 loadUser()를 부른다.
 * 여기서 카카오가 준 회원 정보를 읽어 우리 DB의 User로 저장(또는 갱신)한다.
 */
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. 부모 클래스가 카카오의 user-info-uri를 호출해서 회원 정보를 가져온다.
        OAuth2User kakaoUser = super.loadUser(userRequest);
        Map<String, Object> attributes = kakaoUser.getAttributes();

        // 2. 카카오 응답에서 필요한 값 꺼내기
        Long kakaoId = ((Number) attributes.get("id")).longValue();
        String nickname = extractNickname(attributes);

        // 3. 처음 온 사람이면 회원가입, 이미 있으면 닉네임만 최신으로
        //    (단, 사용자가 우리 서비스에서 닉네임을 직접 정했으면 카카오 닉네임으로 덮어쓰지 않는다 → User.updateNickname)
        User user = userRepository.findByKakaoId(kakaoId)
                .map(found -> {
                    found.updateNickname(nickname);
                    return found;
                })
                .orElseGet(() -> userRepository.save(new User(kakaoId, nickname)));

        // 4. 로그인 정보에 우리 서비스의 회원 번호(userId)를 같이 넣어 둔다.
        Map<String, Object> newAttributes = new HashMap<>(attributes);
        newAttributes.put("userId", user.getId());

        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                newAttributes,
                "id"
        );
    }

    // 카카오 응답: { "id": 123, "kakao_account": { "profile": { "nickname": "동이" } }, ... }
    @SuppressWarnings("unchecked")
    private String extractNickname(Map<String, Object> attributes) {
        Map<String, Object> account = (Map<String, Object>) attributes.get("kakao_account");
        if (account != null && account.get("profile") instanceof Map<?, ?> profile) {
            Object nickname = profile.get("nickname");
            if (nickname != null) {
                return nickname.toString();
            }
        }
        Map<String, Object> properties = (Map<String, Object>) attributes.get("properties");
        if (properties != null && properties.get("nickname") != null) {
            return properties.get("nickname").toString();
        }
        return "독자";
    }
}
