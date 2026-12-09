package com.example.musiclog.domain.music.repository;

import com.example.musiclog.domain.music.entity.Music;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MusicRepository extends JpaRepository<Music, Long> {
    Optional<Music> findByTrackId(Long trackId);
}
