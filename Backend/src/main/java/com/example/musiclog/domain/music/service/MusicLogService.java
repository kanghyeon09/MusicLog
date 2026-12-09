package com.example.musiclog.domain.music.service;

import com.example.musiclog.domain.music.dto.reqeust.CreateMusicLogRequest;
import com.example.musiclog.domain.music.dto.reqeust.TrackRequest;
import com.example.musiclog.domain.music.dto.reqeust.UpdateMusicLogRequest;
import com.example.musiclog.domain.music.dto.response.CreateMusicLogResponse;
import com.example.musiclog.domain.music.dto.response.MusicLogListResponse;
import com.example.musiclog.domain.music.dto.response.MusicLogResponse;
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
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class MusicLogService {

    private final MusicLogRepository musicLogRepository;
    private final MusicRepository musicRepository;
    private final UserRepository userRepository;
    private final FriendShipRepository friendShipRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Transactional
    public CreateMusicLogResponse createMusicLog(Long userId, CreateMusicLogRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("사용자를 찾을 수 없습니다."));
        Music music = findOrCreateMusic(request);

        if (request.getEmotion() == null || request.getEmotion().isBlank()) {
            throw new BusinessException("감정을 입력해 주세요.");
        }
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new BusinessException("기록 제목을 입력해 주세요.");
        }
        if (request.getComment() == null) {
            throw new BusinessException("감상평을 입력해 주세요.");
        }
        if (request.getImageUrl() == null || request.getImageUrl().isBlank()) {
            throw new BusinessException("이미지 URL을 입력해 주세요.");
        }

        MusicLog musicLog = MusicLog.builder()
                .user(user)
                .music(music)
                .title(request.getTitle())
                .emotion(request.getEmotion())
                .comment(request.getComment())
                .recordDate(request.getRecordDate())
                .imageUrl(request.getImageUrl())
                .logVisibility(request.getVisibility() == null ? Visibility.PUBLIC : request.getVisibility())
                .build();
        MusicLog savedMusicLog = musicLogRepository.save(musicLog);
        return CreateMusicLogResponse.from(savedMusicLog);
    }

    @Transactional(readOnly = true)
    public MusicLogResponse getMusicLog(Long logId, Long viewerId) {
        if (viewerId == null) {
            throw new BusinessException("로그인이 필요합니다.", HttpStatus.UNAUTHORIZED);
        }

        MusicLog musicLog = musicLogRepository.findById(logId)
                .orElseThrow(() -> new BusinessException("감정 기록을 찾을 수 없습니다.", HttpStatus.NOT_FOUND));

        Long ownerId = musicLog.getUser().getId();
        if (ownerId.equals(viewerId) || musicLog.getLogVisibility() == Visibility.PUBLIC) {
            return MusicLogResponse.from(musicLog);
        }

        if (musicLog.getLogVisibility() == Visibility.FRIENDS) {
            boolean acceptedFriendship =
                    friendShipRepository.existsByRequester_IdAndAddressee_IdAndStatus(
                            ownerId, viewerId, FriendshipStatus.ACCEPTED)
                    || friendShipRepository.existsByRequester_IdAndAddressee_IdAndStatus(
                            viewerId, ownerId, FriendshipStatus.ACCEPTED);
            if (acceptedFriendship) {
                return MusicLogResponse.from(musicLog);
            }
        }

        throw new BusinessException("이 감정 기록을 조회할 권한이 없습니다.", HttpStatus.FORBIDDEN);
    }

    @Transactional(readOnly = true)
    public List<MusicLogListResponse> getMusicLogs(Long profileUserId, Long viewerId) {
        if (viewerId == null) {
            throw new BusinessException("로그인이 필요합니다.", HttpStatus.UNAUTHORIZED);
        }

        User profileUser = userRepository.findById(profileUserId)
                .orElseThrow(() -> new BusinessException("사용자를 찾을 수 없습니다.", HttpStatus.NOT_FOUND));

        List<MusicLog> musicLogs;
        if (profileUser.getId().equals(viewerId)) {
            musicLogs = musicLogRepository.findAllByUser_IdOrderByRecordDateDesc(profileUserId);
        } else {
            boolean acceptedFriendship =
                    friendShipRepository.existsByRequester_IdAndAddressee_IdAndStatus(
                            profileUserId, viewerId, FriendshipStatus.ACCEPTED)
                    || friendShipRepository.existsByRequester_IdAndAddressee_IdAndStatus(
                            viewerId, profileUserId, FriendshipStatus.ACCEPTED);
            List<Visibility> visibleScopes = acceptedFriendship
                    ? List.of(Visibility.PUBLIC, Visibility.FRIENDS)
                    : List.of(Visibility.PUBLIC);
            musicLogs = musicLogRepository
                    .findAllByUser_IdAndLogVisibilityInOrderByRecordDateDesc(
                            profileUserId, visibleScopes);
        }

        return musicLogs.stream()
                .map(MusicLogListResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteMusicLog(Long logId, Long userId) {
        if (userId == null) {
            throw new BusinessException("로그인이 필요합니다.", HttpStatus.UNAUTHORIZED);
        }

        MusicLog musicLog = musicLogRepository.findById(logId)
                .orElseThrow(() ->
                        new BusinessException("감정 기록을 찾을 수 없습니다.", HttpStatus.NOT_FOUND));

        if (!musicLog.getUser().getId().equals(userId)) {
            throw new BusinessException(
                    "본인이 작성한 기록만 삭제할 수 있습니다.",
                    HttpStatus.FORBIDDEN
            );
        }

        musicLogRepository.delete(musicLog);
    }

    @Transactional
    public MusicLogResponse updateMusicLog(Long logId, Long userId, UpdateMusicLogRequest request) {
        if (request == null) { throw new BusinessException("수정할 기록 정보를 입력해 주세요."); }
        MusicLog musicLog = musicLogRepository.findById(logId)
                .orElseThrow(() -> new BusinessException("감정 기록을 찾을 수 없습니다.", HttpStatus.NOT_FOUND));

        if (!musicLog.getUser().getId().equals(userId)) {
            throw new BusinessException("본인이 작성한 기록만 수정할 수 있습니다.", HttpStatus.FORBIDDEN); }

        if (request.getTrack() != null) {
            if (request.getTrack().getTrackId() == null) {throw new BusinessException("선택한 곡의 iTunes trackId가 필요합니다."); }
            Music music = musicRepository.findByTrackId(request.getTrack().getTrackId())
                    .orElseGet(() -> fetchAndSaveMusic(request.getTrack().getTrackId()));
            musicLog.setMusic(music);
        }

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {throw new BusinessException("기록 제목을 입력해 주세요.");}
            musicLog.setTitle(request.getTitle());
        }

        if (request.getEmotion() != null) {
            if (request.getEmotion().isBlank()) {throw new BusinessException("감정을 입력해 주세요.");}
            musicLog.setEmotion(request.getEmotion());
        }

        if (request.getComment() != null) {
            if (request.getComment().isBlank()) {throw new BusinessException("감상평을 입력해 주세요.");}
            musicLog.setComment(request.getComment());
        }

        if (request.getRecordDate() != null) {
            musicLog.setRecordDate(request.getRecordDate());
        }

        if (request.getImageUrl() != null) {
            if (request.getImageUrl().isBlank()) {throw new BusinessException("이미지 URL을 입력해 주세요."); }
            musicLog.setImageUrl(request.getImageUrl());
        }

        if (request.getVisibility() != null) { musicLog.setLogVisibility(request.getVisibility()); }

        return MusicLogResponse.from(musicLog);
    }


    // 요청의 iTunes trackId로 저장된 곡을 찾고, 없으면 iTunes에서 조회해 저장
    private Music findOrCreateMusic(CreateMusicLogRequest request) {
        TrackRequest track = request.getTrack();
        if (track == null || track.getTrackId() == null) {
            throw new BusinessException("선택한 곡의 iTunes trackId가 필요합니다.");
        }

        return musicRepository.findByTrackId(track.getTrackId())
                .orElseGet(() -> fetchAndSaveMusic(track.getTrackId()));
    }

    // iTunes Lookup API에서 곡 정보를 가져와 Music 엔티티로 저장
    private Music fetchAndSaveMusic(Long trackId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://itunes.apple.com/lookup?id=" + trackId))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() != 200) {
                throw new BusinessException("iTunes에서 곡 정보를 가져오지 못했습니다.");
            }

            JsonNode results = objectMapper.readTree(response.body()).path("results");
            if (!results.isArray() || results.isEmpty()) {
                throw new BusinessException("iTunes에서 해당 곡을 찾을 수 없습니다.");
            }

            JsonNode result = results.get(0);
            long responseTrackId = result.path("trackId").asLong(-1);
            String title = result.path("trackName").asText(null);
            String artist = result.path("artistName").asText(null);
            if (responseTrackId != trackId || title == null || artist == null) {
                throw new BusinessException("iTunes 곡 정보의 형식이 올바르지 않습니다.");
            }

            Music music = new Music();
            music.setTrackId(trackId);
            music.setTitle(title);
            music.setArtist(artist);
            music.setAlbum(result.path("collectionName").asText(null));
            music.setAlbumImageUrl(result.path("artworkUrl100").asText(null));
            music.setTrackUrl(result.path("trackViewUrl").asText(null));
            return musicRepository.save(music);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BusinessException("iTunes 곡 정보 요청이 중단되었습니다.");
        } catch (IOException exception) {
            throw new BusinessException("iTunes 곡 정보를 읽는 중 오류가 발생했습니다.");
        }
    }

}
