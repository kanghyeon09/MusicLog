package com.example.musiclog.domain.music.dto.response;

import com.example.musiclog.domain.music.entity.MusicLog;
import com.example.musiclog.global.common.Visibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
public class CreateMusicLogResponse {
    private Long musicId; // music
    private String title;
    private String emotion;
    private String comment;
    private LocalDate recordDate;
    private String imageUrl;
    private Visibility logVisibility;

    public static CreateMusicLogResponse from(MusicLog musicLog) {
        return CreateMusicLogResponse.builder()
                .musicId(musicLog.getMusic().getMusicId())
                .title(musicLog.getTitle())
                .emotion(musicLog.getEmotion())
                .comment(musicLog.getComment())
                .recordDate(musicLog.getRecordDate())
                .imageUrl(musicLog.getImageUrl())
                .logVisibility(musicLog.getLogVisibility())
                .build();
    }
}
