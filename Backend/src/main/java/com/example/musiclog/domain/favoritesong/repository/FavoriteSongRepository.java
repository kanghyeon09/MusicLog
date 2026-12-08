package com.example.musiclog.domain.favoritesong.repository;

import com.example.musiclog.domain.favoritesong.entity.FavoriteSong;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteSongRepository extends JpaRepository<FavoriteSong, Long> {
}
