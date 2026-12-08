package com.example.musiclog.domain.user.dto.response;

import com.example.musiclog.domain.user.entity.User;
import com.example.musiclog.global.common.Visibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@Getter
public class SignupResponse {
    private Long id;
    private String loginId;
    private String nickName;
    private String profileImageUrl;
    private LocalDateTime createdAt;
    private Visibility defaultVisibility;

    public static SignupResponse from(User user) {
        return SignupResponse.builder()
                .id(user.getId())
                .loginId(user.getLoginId())
                .nickName(user.getNickName())
                .profileImageUrl(user.getProfileImageUrl())
                .createdAt(user.getCreatedAt())
                .defaultVisibility(user.getProfileVisibility())
                .build();
    }
}
