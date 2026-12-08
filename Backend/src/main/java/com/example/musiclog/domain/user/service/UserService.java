package com.example.musiclog.domain.user.service;

import com.example.musiclog.domain.user.dto.request.LoginRequest;
import com.example.musiclog.domain.user.dto.request.SignupRequest;
import com.example.musiclog.domain.user.dto.response.LoginResponse;
import com.example.musiclog.domain.user.dto.response.SignupResponse;
import com.example.musiclog.domain.user.entity.User;
import com.example.musiclog.domain.user.repository.UserRepository;
import com.example.musiclog.global.execption.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SignupResponse signup(SignupRequest request) {
        if (repository.existsByLoginId(request.getLoginId())) {
            throw new BusinessException("이미 사용하고 있는 아이디입니다.");
        }

        User user = User.builder()
                .loginId(request.getLoginId())
                .password(passwordEncoder.encode(request.getPassword()))
                .nickName(request.getNickName())
                .profileVisibility(request.getDefaultVisibility())
                .createdAt(LocalDateTime.now())
                .build();

        return SignupResponse.from(repository.save(user));
    }

    public LoginResponse login(LoginRequest request) {
        User user = repository.findByLoginId(request.getLoginId())
                .orElseThrow(() -> new BusinessException("잘못된 아이디이거나 비밀번호입니다."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("잘못된 아이디이거나 비밀번호입니다.");
        }

        return LoginResponse.from(user);
    }

}
