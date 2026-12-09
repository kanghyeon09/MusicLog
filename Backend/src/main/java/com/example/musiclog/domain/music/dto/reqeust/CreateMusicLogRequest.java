package com.example.musiclog.domain.music.dto.reqeust;

import com.example.musiclog.global.common.Visibility;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateMusicLogRequest {
    private Long musicId;
    private String title;
    private TrackRequest track;
    private String emotion;
    private String comment;
    private LocalDate recordDate;
    private String imageUrl;
    private Visibility visibility;
}
