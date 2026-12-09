package com.example.musiclog.domain.music.repository;

import com.example.musiclog.domain.music.entity.MusicLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MusicLogRepository extends JpaRepository<MusicLog, Long> {
}
