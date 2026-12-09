package com.example.musiclog.domain.music.controller;

import com.example.musiclog.domain.music.dto.reqeust.CreateMusicLogRequest;
import com.example.musiclog.domain.music.dto.response.CreateMusicLogResponse;
import com.example.musiclog.domain.music.service.MusicLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/logs")
public class MusicLogController {
    private final MusicLogService musicLogService;

    @PostMapping
    public ResponseEntity<CreateMusicLogResponse> createMusicLog(
            @RequestParam Long userId,
            @RequestBody CreateMusicLogRequest request
    ) {
        if (request.getTrack() == null
                || request.getTrack().getTrackId() == null
                || request.getEmotion() == null || request.getEmotion().isBlank()
                || request.getComment() == null || request.getComment().isBlank()
                || request.getImageUrl() == null || request.getImageUrl().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        CreateMusicLogResponse response = musicLogService.createMusicLog(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
