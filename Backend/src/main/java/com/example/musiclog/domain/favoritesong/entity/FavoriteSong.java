package com.example.musiclog.domain.favoritesong.entity;

import com.example.musiclog.domain.music.entity.Music;
import com.example.musiclog.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "favorite_songs",
    // 한 사용자가 똑같은 노래를 중복으로 찜(좋아요)하는 것을 DB 차원에서 방지
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "music_id"}))
public class FavoriteSong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long favoriteSongId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "music_id", nullable = false)
    private Music music;

    private LocalDateTime createdAt;
}
