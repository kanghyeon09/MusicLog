package com.example.musiclog.domain.music.dto.reqeust;

import com.example.musiclog.global.common.Visibility;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class UpdateMusicLogRequest {
    private TrackRequest track;
    private String title;
    private String emotion;
    private String comment;
    private LocalDate recordDate;
    private String imageUrl;
    private Visibility visibility;
}
