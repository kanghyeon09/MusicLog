package com.example.musiclog.domain.musiclog.repository;

import com.example.musiclog.domain.musiclog.entity.MusicLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MusicLogRepository extends JpaRepository<MusicLog, Long> {
}
