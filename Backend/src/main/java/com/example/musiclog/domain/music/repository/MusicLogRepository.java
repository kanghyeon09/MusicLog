package com.example.musiclog.domain.music.repository;

import com.example.musiclog.domain.music.entity.MusicLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import com.example.musiclog.global.common.Visibility;

public interface MusicLogRepository extends JpaRepository<MusicLog, Long> {
    List<MusicLog> findAllByUser_IdOrderByRecordDateDesc(Long userId);

    List<MusicLog> findAllByUser_IdAndLogVisibilityInOrderByRecordDateDesc(
            Long userId,
            Collection<Visibility> visibilities
    );
}
