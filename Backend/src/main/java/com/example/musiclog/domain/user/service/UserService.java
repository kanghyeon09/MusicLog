package com.example.musiclog.domain.user.service;

import com.example.musiclog.domain.user.dto.request.LoginRequest;
import com.example.musiclog.domain.user.dto.request.SignupRequest;
import com.example.musiclog.domain.user.dto.response.LoginResponse;
import com.example.musiclog.domain.user.dto.response.SignupResponse;
import com.example.musiclog.domain.user.entity.User;
import com.example.musiclog.domain.user.repository.UserRepository;
import com.example.musiclog.global.execption.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SignupResponse signup(SignupRequest request) {
        if (request == null) {
            throw new BusinessException("회원가입 정보를 입력해 주세요.");
        }

        String loginId = normalize(request.getLoginId());
        String nickname = normalize(request.getNickName());
        String password = request.getPassword();
        if (loginId.isEmpty() || loginId.length() > 50) {
            throw new BusinessException("아이디는 1자 이상 50자 이하로 입력해 주세요.");
        }
        if (nickname.isEmpty() || nickname.length() > 25) {
            throw new BusinessException("닉네임은 1자 이상 25자 이하로 입력해 주세요.");
        }
        if (password == null || password.length() < 8) {
            throw new BusinessException("비밀번호는 8자 이상 입력해 주세요.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException("비밀번호는 UTF-8 기준 72바이트 이하로 입력해 주세요.");
        }
        if (!password.equals(request.getPasswordConfirm())) {
            throw new BusinessException("비밀번호 확인이 일치하지 않습니다.");
        }
        if (repository.existsByLoginId(loginId)) {
            throw new BusinessException("이미 사용 중인 아이디입니다.", HttpStatus.CONFLICT);
        }

        User user = User.builder()
                .loginId(loginId)
                .password(passwordEncoder.encode(password))
                .nickName(nickname)
                .profileVisibility(request.getDefaultVisibility() == null
                        ? com.example.musiclog.global.common.Visibility.PUBLIC
                        : request.getDefaultVisibility())
                .createdAt(LocalDateTime.now())
                .build();

        return SignupResponse.from(repository.save(user));
    }

    public LoginResponse login(LoginRequest request) {
        if (request == null || normalize(request.getLoginId()).isEmpty() || request.getPassword() == null) {
            throw new BusinessException("아이디와 비밀번호를 입력해 주세요.");
        }

        String loginId = normalize(request.getLoginId());
        String password = request.getPassword();
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw loginFailed();
        }

        User user = repository.findByLoginId(loginId).orElseThrow(this::loginFailed);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw loginFailed();
        }

        return LoginResponse.from(user);
    }

    public LoginResponse findById(Long id) {
        User user = repository.findById(id).orElseThrow(this::loginFailed);
        return LoginResponse.from(user);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private BusinessException loginFailed() {
        return new BusinessException("아이디 또는 비밀번호가 올바르지 않습니다.", HttpStatus.UNAUTHORIZED);
    }

}
