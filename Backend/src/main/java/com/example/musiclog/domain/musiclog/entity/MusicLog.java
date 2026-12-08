package com.example.musiclog.domain.musiclog.entity;

import com.example.musiclog.domain.music.entity.Music;
import com.example.musiclog.domain.user.entity.User;
import com.example.musiclog.global.common.Visibility;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "music_logs")
public class MusicLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long logId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "music_id", nullable = false)
    private Music music;

    private LocalDate recordDate;

    @Column(nullable = false, length = 25)
    private String title;

    @Column(nullable = false, length = 50)
    private String emotion;

    @Column(nullable = false)
    private String comment;


    @Column(nullable = false, length = 500)
    private String ImageUrl;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private Visibility logVisibility = Visibility.PUBLIC;

}
