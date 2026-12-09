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
public class MusicLogResponse {
    private Long logId;
    private Long userId;
    private String nickName;
    private String profileImageUrl;
    private String title;
    private String artist;
    private String albumImageUrl;
    private String imageUrl;
    private LocalDate recordDate;
    private String emotion;
    private String comment;
    private Visibility visibility;

    public static MusicLogResponse from(MusicLog musicLog) {
        return MusicLogResponse.builder()
                .logId(musicLog.getLogId())
                .userId(musicLog.getUser().getId())
                .nickName(musicLog.getUser().getNickName())
                .profileImageUrl(musicLog.getUser().getProfileImageUrl())
                .title(musicLog.getMusic().getTitle())
                .artist(musicLog.getMusic().getArtist())
                .albumImageUrl(musicLog.getMusic().getAlbumImageUrl())
                .imageUrl(musicLog.getImageUrl())
                .recordDate(musicLog.getRecordDate())
                .emotion(musicLog.getEmotion())
                .comment(musicLog.getComment())
                .visibility(musicLog.getLogVisibility())
                .build();
    }
}