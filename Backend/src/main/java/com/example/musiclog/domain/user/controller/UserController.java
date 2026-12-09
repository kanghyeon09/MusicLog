package com.example.musiclog.domain.user.controller;

import com.example.musiclog.domain.user.dto.request.LoginRequest;
import com.example.musiclog.domain.user.dto.request.SignupRequest;
import com.example.musiclog.domain.user.dto.response.LoginResponse;
import com.example.musiclog.domain.user.dto.response.SignupResponse;
import com.example.musiclog.domain.user.service.UserService;
import com.example.musiclog.global.execption.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private static final String SESSION_USER_ID = "musiclog.userId";

    private final UserService userService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public SignupResponse signup(
            @RequestBody SignupRequest request,
            HttpServletRequest servletRequest
    ) {
        SignupResponse response = userService.signup(request);
        startSession(servletRequest, response.getId());
        return response;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        LoginResponse response = userService.login(request);
        startSession(servletRequest, response.getId());
        return response;
    }

    @GetMapping("/me")
    public LoginResponse currentUser(HttpServletRequest servletRequest) {
        HttpSession session = servletRequest.getSession(false);
        if (session == null) {
            throw new BusinessException("로그인이 필요합니다.", HttpStatus.UNAUTHORIZED);
        }

        Object userId = session.getAttribute(SESSION_USER_ID);
        if (!(userId instanceof Long id)) {
            throw new BusinessException("로그인이 필요합니다.", HttpStatus.UNAUTHORIZED);
        }

        return userService.findById(id);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest servletRequest) {
        HttpSession session = servletRequest.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.noContent().build();
    }

    private void startSession(HttpServletRequest request, Long userId) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            session = request.getSession(true);
        } else {
            request.changeSessionId();
        }
        session.setAttribute(SESSION_USER_ID, userId);
    }
}
