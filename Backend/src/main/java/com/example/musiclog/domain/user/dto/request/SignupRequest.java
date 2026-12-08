package com.example.musiclog.domain.user.dto.request;

import com.example.musiclog.global.common.Visibility;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequest {
    private String loginId;
    private String password;
    private String passwordConfirm;
    private String nickName;
    private Visibility defaultVisibility;

}
