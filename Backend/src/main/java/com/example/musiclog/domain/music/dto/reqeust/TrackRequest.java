package com.example.musiclog.domain.music.dto.reqeust;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TrackRequest {
    private Long trackId;
    private String title;
    private String artist;
    private String album;
    private String albumImageUrl;
    private String trackUrl;
}
