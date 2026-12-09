package com.example.musiclog.domain.music.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "musics",
        uniqueConstraints = @UniqueConstraint(name = "uk_musics_track_id", columnNames = "track_id")
)
public class Music {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long musicId;

    @Column(name = "track_id", nullable = false)
    private Long trackId; // iTunes trackId

    @Column(nullable = false)
    private String title; // iTunes trackName

    @Column(nullable = false)
    private String artist; // iTunes artistName

    private String Album; // iTunes collectionName

    @Column(length = 500)
    private String albumImageUrl;  // iTunes artworkUrl100

    private String trackUrl;
}
