package com.example.musiclog.domain.music.repository;

import com.example.musiclog.domain.music.entity.Music;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MusicRepository extends JpaRepository<Music, Long> {
}
