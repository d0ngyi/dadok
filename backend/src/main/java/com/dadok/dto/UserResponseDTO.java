package com.dadok.dto;

import com.dadok.entity.User;

// nicknameSet: 닉네임을 직접 정했는지 (false 면 프론트가 닉네임 설정 화면으로 보낸다)
// loginType: "email" 또는 "kakao" (설정 화면에서 비밀번호 변경을 보여줄지 정할 때 쓴다)
// emailVerified: 이메일 인증을 마쳤는지 (카카오 회원은 늘 true 로 보낸다 → 인증 안내를 띄우지 않게)
public record UserResponseDTO(Long id, String nickname, boolean nicknameSet, String email, String loginType, boolean emailVerified) {

    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(user.getId(), user.getNickname(), user.isNicknameSet(),
                user.getEmail(), user.getPassword() != null ? "email" : "kakao",
                user.getPassword() == null || user.isEmailVerified());
    }
}
