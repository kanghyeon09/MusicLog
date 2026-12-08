package com.example.musiclog.domain.user.entity;

import com.example.musiclog.grobal.common.FriendshipStatus;
import com.example.musiclog.grobal.common.Visibility;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;


@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true, length = 50)
    private String loginId;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 25)
    private String nickName;

    @Column(length = 500)
    private String profileImageUrl;

    private LocalDateTime createdAt;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private Visibility profileVisibility = Visibility.PUBLIC;
}
