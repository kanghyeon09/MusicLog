package com.example.musiclog.domain.friendship.repository;

import com.example.musiclog.domain.friendship.entity.FriendShip;
import com.example.musiclog.global.common.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FriendShipRepository extends JpaRepository<FriendShip, Long> {
    boolean existsByRequester_IdAndAddressee_IdAndStatus(
            Long requesterId,
            Long addresseeId,
            FriendshipStatus status
    );
}
