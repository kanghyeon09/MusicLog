package com.example.musiclog.domain.music.service;

import com.example.musiclog.domain.music.dto.reqeust.CreateMusicLogRequest;
import com.example.musiclog.domain.music.dto.reqeust.TrackRequest;
import com.example.musiclog.domain.music.entity.Music;
import com.example.musiclog.domain.music.entity.MusicLog;
import com.example.musiclog.domain.music.repository.MusicLogRepository;
import com.example.musiclog.domain.music.repository.MusicRepository;
import com.example.musiclog.domain.friendship.repository.FriendShipRepository;
import com.example.musiclog.domain.user.entity.User;
import com.example.musiclog.domain.user.repository.UserRepository;
import com.example.musiclog.global.common.FriendshipStatus;
import com.example.musiclog.global.common.Visibility;
import com.example.musiclog.global.execption.BusinessException;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MusicLogServiceTest {

    @Mock
    private MusicLogRepository musicLogRepository;

    @Mock
    private MusicRepository musicRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FriendShipRepository friendShipRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private MusicLogService musicLogService;

    @Test
    void createsMusicLogUsingMusicAlreadyInDatabase() {
        Long userId = 1L;
        Long trackId = 12345L;

        User user = User.builder().id(userId).build();
        Music cachedMusic = new Music(
                10L,
                trackId,
                "저장된 곡 제목",
                "저장된 아티스트",
                "저장된 앨범",
                "https://example.com/album.jpg",
                "https://example.com/track"
        );

        CreateMusicLogRequest request = new CreateMusicLogRequest(
                null,
                new TrackRequest(trackId, "요청 곡 제목", "요청 아티스트", null, null, null),
                "행복",
                "테스트 감상평",
                LocalDate.of(2026, 12, 9),
                "https://example.com/log.jpg",
                Visibility.PUBLIC
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(musicRepository.findByTrackId(trackId)).thenReturn(Optional.of(cachedMusic));
        when(musicLogRepository.save(any(MusicLog.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        musicLogService.createMusicLog(userId, request);

        ArgumentCaptor<MusicLog> logCaptor = ArgumentCaptor.forClass(MusicLog.class);
        verify(musicLogRepository).save(logCaptor.capture());

        MusicLog savedLog = logCaptor.getValue();
        assertSame(cachedMusic, savedLog.getMusic());
        assertEquals("저장된 곡 제목", savedLog.getTitle());
        assertEquals("행복", savedLog.getEmotion());

        verify(musicRepository).findByTrackId(trackId);
        verify(musicRepository, never()).save(any(Music.class));
    }

    @Test
    void allowsAnonymousViewerToReadPublicMusicLog() {
        MusicLog musicLog = musicLog(10L, Visibility.PUBLIC);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(musicLog));

        musicLogService.getMusicLog(10L, null);

        verify(friendShipRepository, never())
                .existsByRequester_IdAndAddressee_IdAndStatus(any(), any(), any());
    }

    @Test
    void allowsFriendToReadFriendsOnlyMusicLog() {
        MusicLog musicLog = musicLog(10L, Visibility.FRIENDS);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(musicLog));
        when(friendShipRepository.existsByRequester_IdAndAddressee_IdAndStatus(
                1L, 2L, FriendshipStatus.ACCEPTED)).thenReturn(true);

        musicLogService.getMusicLog(10L, 2L);

        verify(friendShipRepository).existsByRequester_IdAndAddressee_IdAndStatus(
                1L, 2L, FriendshipStatus.ACCEPTED);
    }

    @Test
    void deniesNonFriendAccessToFriendsOnlyMusicLog() {
        MusicLog musicLog = musicLog(10L, Visibility.FRIENDS);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(musicLog));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> musicLogService.getMusicLog(10L, 2L)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    @Test
    void deniesAnonymousAccessToPrivateMusicLog() {
        MusicLog musicLog = musicLog(10L, Visibility.PRIVATE);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(musicLog));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> musicLogService.getMusicLog(10L, null)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }

    @Test
    void allowsOwnerToReadPrivateMusicLog() {
        MusicLog musicLog = musicLog(10L, Visibility.PRIVATE);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(musicLog));

        musicLogService.getMusicLog(10L, 1L);
    }

    private MusicLog musicLog(Long logId, Visibility visibility) {
        Music music = new Music(10L, 12345L, "노래 제목", "아티스트", "앨범", null, null);
        return MusicLog.builder()
                .logId(logId)
                .user(User.builder().id(1L).build())
                .music(music)
                .title(music.getTitle())
                .emotion("행복")
                .comment("감상평")
                .imageUrl("https://example.com/image.jpg")
                .logVisibility(visibility)
                .build();
    }
}