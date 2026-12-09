package com.example.musiclog.domain.music.controller;

import com.example.musiclog.domain.music.dto.reqeust.CreateMusicLogRequest;
import com.example.musiclog.domain.music.dto.reqeust.UpdateMusicLogRequest;
import com.example.musiclog.domain.music.dto.response.CreateMusicLogResponse;
import com.example.musiclog.domain.music.dto.response.MusicLogListResponse;
import com.example.musiclog.domain.music.dto.response.MusicLogResponse;
import com.example.musiclog.domain.music.service.MusicLogService;
import com.example.musiclog.global.execption.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/logs")
public class MusicLogController {
    private static final String SESSION_USER_ID = "musiclog.userId";

    private final MusicLogService musicLogService;

    @PostMapping
    public ResponseEntity<CreateMusicLogResponse> createMusicLog(
            @RequestBody CreateMusicLogRequest request,
            HttpServletRequest servletRequest
    ) {
        if (request == null
                || request.getTrack() == null // music에 정보 자체가 없을떄
                || request.getTrack().getTrackId() == null // music에 정보는 있지만 trackId가 없을떄
                || request.getTitle() == null || request.getTitle().isBlank()
                || request.getEmotion() == null || request.getEmotion().isBlank()
                || request.getComment() == null || request.getComment().isBlank()
                || request.getImageUrl() == null || request.getImageUrl().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
             }
        Long userId = getSessionUserId(servletRequest, true);
        CreateMusicLogResponse response = musicLogService.createMusicLog(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{logId}")
    public ResponseEntity<MusicLogResponse> getMusicLog(
            @PathVariable Long logId,
            HttpServletRequest servletRequest
    ) {
        Long viewerId = getSessionUserId(servletRequest, true);
        return ResponseEntity.ok(musicLogService.getMusicLog(logId, viewerId));
    }

    @GetMapping
    public ResponseEntity<List<MusicLogListResponse>> getMusicLogs(
            @RequestParam Long userId,
            HttpServletRequest servletRequest
    ) {
        Long viewerId = getSessionUserId(servletRequest, true);
        return ResponseEntity.ok(musicLogService.getMusicLogs(userId, viewerId));
    }

    private Long getSessionUserId(HttpServletRequest request, boolean required) {
        HttpSession session = request.getSession(false);
        Object userId = session == null ? null : session.getAttribute(SESSION_USER_ID);
        if (userId instanceof Long id) { return id; }
        if (required) {
            throw new BusinessException("로그인이 필요합니다.", HttpStatus.UNAUTHORIZED);
        }
        return null;
    }

    @DeleteMapping("/{logId}")
    public ResponseEntity<Void> deleteMusicLog(
            @PathVariable Long logId,
            HttpServletRequest servletRequest
    ) {
        Long userId = getSessionUserId(servletRequest, true);
        musicLogService.deleteMusicLog(logId, userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{logId}")
    public ResponseEntity<MusicLogResponse> updateMusicLog(
            @PathVariable Long logId,
            @RequestBody UpdateMusicLogRequest request,
            HttpServletRequest servletRequest
    ) {
        Long userId = getSessionUserId(servletRequest, true);
        return ResponseEntity.ok(musicLogService.updateMusicLog(logId, userId, request));
    }
}
