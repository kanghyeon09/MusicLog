package com.example.musiclog.domain.music.dto.response;

import com.example.musiclog.domain.music.entity.MusicLog;
import com.example.musiclog.global.common.Visibility;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class MusicLogListResponse {
    private Long logId;
    private Long musicId;
    private String title;
    private String artist;
    private String albumImageUrl;
    private LocalDate recordDate;
    private String emotion;
    private Visibility visibility;

    public static MusicLogListResponse from(MusicLog musicLog) {
        return MusicLogListResponse.builder()
                .logId(musicLog.getLogId())
                .musicId(musicLog.getMusic().getMusicId())
                .title(musicLog.getMusic().getTitle())
                .artist(musicLog.getMusic().getArtist())
                .albumImageUrl(musicLog.getMusic().getAlbumImageUrl())
                .recordDate(musicLog.getRecordDate())
                .emotion(musicLog.getEmotion())
                .visibility(musicLog.getLogVisibility())
                .build();
    }
}
