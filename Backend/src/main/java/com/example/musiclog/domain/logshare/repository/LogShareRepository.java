package com.example.musiclog.domain.logshare.repository;

import com.example.musiclog.domain.logshare.entity.LogShare;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogShareRepository extends JpaRepository<LogShare, Long> {
}
