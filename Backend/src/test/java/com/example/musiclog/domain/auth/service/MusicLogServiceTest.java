package com.example.musiclog.domain.auth.service;

import com.example.musiclog.domain.music.dto.reqeust.UpdateMusicLogRequest;
import com.example.musiclog.domain.music.dto.response.MusicLogResponse;
import com.example.musiclog.domain.music.dto.reqeust.CreateMusicLogRequest;
import com.example.musiclog.domain.music.dto.reqeust.TrackRequest;
import com.example.musiclog.domain.music.dto.response.MusicLogListResponse;
import com.example.musiclog.domain.music.entity.Music;
import com.example.musiclog.domain.music.entity.MusicLog;
import com.example.musiclog.domain.music.repository.MusicLogRepository;
import com.example.musiclog.domain.music.repository.MusicRepository;
import com.example.musiclog.domain.friendship.repository.FriendShipRepository;
import com.example.musiclog.domain.music.service.MusicLogService;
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
import java.util.List;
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
                "내 감정 기록 제목",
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
        assertEquals("내 감정 기록 제목", savedLog.getTitle());
        assertEquals("행복", savedLog.getEmotion());

        verify(musicRepository).findByTrackId(trackId);
        verify(musicRepository, never()).save(any(Music.class));
    }

    @Test
    void allowsLoggedInViewerToReadPublicMusicLog() {
        MusicLog musicLog = musicLog(10L, Visibility.PUBLIC);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(musicLog));

        musicLogService.getMusicLog(10L, 2L);

        verify(friendShipRepository, never())
                .existsByRequester_IdAndAddressee_IdAndStatus(any(), any(), any());
    }

    @Test
    void deniesAnonymousViewerEvenForPublicMusicLog() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> musicLogService.getMusicLog(10L, null)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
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

    @Test
    void returnsAllVisibilityLevelsForOwnProfile() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).build()));
        when(musicLogRepository.findAllByUser_IdOrderByRecordDateDesc(1L))
                .thenReturn(List.of(musicLog(10L, Visibility.PRIVATE)));

        List<MusicLogListResponse> result = musicLogService.getMusicLogs(1L, 1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getLogId());
        verify(friendShipRepository, never())
                .existsByRequester_IdAndAddressee_IdAndStatus(any(), any(), any());
    }

    @Test
    void returnsPublicAndFriendsRecordsForAcceptedFriend() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).build()));
        when(friendShipRepository.existsByRequester_IdAndAddressee_IdAndStatus(
                1L, 2L, FriendshipStatus.ACCEPTED)).thenReturn(true);
        when(musicLogRepository.findAllByUser_IdAndLogVisibilityInOrderByRecordDateDesc(
                1L, List.of(Visibility.PUBLIC, Visibility.FRIENDS)))
                .thenReturn(List.of(musicLog(10L, Visibility.PUBLIC), musicLog(11L, Visibility.FRIENDS)));

        List<MusicLogListResponse> result = musicLogService.getMusicLogs(1L, 2L);

        assertEquals(2, result.size());
        verify(musicLogRepository).findAllByUser_IdAndLogVisibilityInOrderByRecordDateDesc(
                1L, List.of(Visibility.PUBLIC, Visibility.FRIENDS));
    }

    @Test
    void returnsOnlyPublicRecordsForNonFriend() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(User.builder().id(1L).build()));
        when(musicLogRepository.findAllByUser_IdAndLogVisibilityInOrderByRecordDateDesc(
                1L, List.of(Visibility.PUBLIC)))
                .thenReturn(List.of(musicLog(10L, Visibility.PUBLIC)));

        List<MusicLogListResponse> result = musicLogService.getMusicLogs(1L, 2L);

        assertEquals(1, result.size());
        assertEquals(Visibility.PUBLIC, result.get(0).getVisibility());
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

    @Test
    void returnsMusicLogDetailForOwner() {
        User owner = User.builder()
                .id(1L)
                .nickName("테스트 사용자")
                .profileImageUrl("https://example.com/profile.jpg")
                .build();

        Music music = new Music(
                10L,
                12345L,
                "노래 제목",
                "아티스트",
                "앨범",
                "https://example.com/album.jpg",
                "https://example.com/track"
        );

        MusicLog log = MusicLog.builder()
                .logId(20L)
                .user(owner)
                .music(music)
                .title(music.getTitle())
                .emotion("행복")
                .comment("테스트 감상평")
                .recordDate(LocalDate.of(2026, 12, 9))
                .imageUrl("https://example.com/photo.jpg")
                .logVisibility(Visibility.PRIVATE)
                .build();

        when(musicLogRepository.findById(20L)).thenReturn(Optional.of(log));

        MusicLogResponse response = musicLogService.getMusicLog(20L, 1L);

        assertEquals(20L, response.getLogId());
        assertEquals(1L, response.getUserId());
        assertEquals("테스트 사용자", response.getNickName());
        assertEquals("노래 제목", response.getTitle());
        assertEquals("아티스트", response.getArtist());
        assertEquals("https://example.com/album.jpg", response.getAlbumImageUrl());
        assertEquals("https://example.com/photo.jpg", response.getImageUrl());
        assertEquals("행복", response.getEmotion());
        assertEquals("테스트 감상평", response.getComment());
        assertEquals(Visibility.PRIVATE, response.getVisibility());
    }

    @Test
    void updatesMusicLogFieldsForOwner() {
        MusicLog log = musicLog(10L, Visibility.PUBLIC);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(log));

        UpdateMusicLogRequest request = new UpdateMusicLogRequest(
                null, // 곡은 변경하지 않음
                "새 기록 제목",
                "평온",
                "수정된 감상평",
                LocalDate.of(2026, 12, 10),
                "https://example.com/new-image.jpg",
                Visibility.FRIENDS
        );

        MusicLogResponse response = musicLogService.updateMusicLog(10L, 1L, request);

        assertEquals("새 기록 제목", response.getTitle());
        assertEquals("평온", response.getEmotion());
        assertEquals("수정된 감상평", response.getComment());
        assertEquals(LocalDate.of(2026, 12, 10), response.getRecordDate());
        assertEquals("https://example.com/new-image.jpg", response.getImageUrl());
        assertEquals(Visibility.FRIENDS, response.getVisibility());
    }

    @Test
    void rejectsUpdateByNonOwner() {
        MusicLog log = musicLog(10L, Visibility.PUBLIC);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(log));

        UpdateMusicLogRequest request = new UpdateMusicLogRequest(
                null, "새 기록 제목", null, null, null, null, null
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> musicLogService.updateMusicLog(10L, 2L, request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    @Test
    void deletesMusicLogForOwner() {
        MusicLog log = musicLog(10L, Visibility.PUBLIC);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(log));

        musicLogService.deleteMusicLog(10L, 1L);

        verify(musicLogRepository).delete(log);
    }

    @Test
    void rejectsDeleteByNonOwner() {
        MusicLog log = musicLog(10L, Visibility.PUBLIC);
        when(musicLogRepository.findById(10L)).thenReturn(Optional.of(log));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> musicLogService.deleteMusicLog(10L, 2L)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        verify(musicLogRepository, never()).delete(any(MusicLog.class));
    }
}