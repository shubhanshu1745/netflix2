package com.netflix.user.service;

import com.netflix.common.exception.ResourceNotFoundException;
import com.netflix.user.dto.UserDto;
import com.netflix.user.entity.Device;
import com.netflix.user.entity.UserProfile;
import com.netflix.user.entity.ViewingHistory;
import com.netflix.user.entity.Watchlist;
import com.netflix.user.repository.DeviceRepository;
import com.netflix.user.repository.UserProfileRepository;
import com.netflix.user.repository.ViewingHistoryRepository;
import com.netflix.user.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository profileRepository;
    private final WatchlistRepository watchlistRepository;
    private final ViewingHistoryRepository historyRepository;
    private final DeviceRepository deviceRepository;

    // Profile operations
    public UserProfile getProfile(String userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found: " + userId));
    }

    public UserProfile createProfile(UserDto.CreateProfileRequest request) {
        UserProfile profile = UserProfile.builder()
                .userId(request.getUserId())
                .name(request.getName())
                .avatarUrl(request.getAvatarUrl())
                .preferences(request.getPreferences())
                .build();
        return profileRepository.save(profile);
    }

    public UserProfile updateProfile(String userId, UserDto.UpdateProfileRequest request) {
        UserProfile profile = getProfile(userId);
        if (request.getName() != null) profile.setName(request.getName());
        if (request.getAvatarUrl() != null) profile.setAvatarUrl(request.getAvatarUrl());
        if (request.getPreferences() != null) profile.setPreferences(request.getPreferences());
        return profileRepository.save(profile);
    }

    // Watchlist operations
    public List<Watchlist> getWatchlist(String userId) {
        return watchlistRepository.findByUserIdOrderByAddedAtDesc(userId);
    }

    public Watchlist addToWatchlist(String userId, String videoId) {
        // Check if already exists
        if (watchlistRepository.findByUserIdAndVideoId(userId, videoId).isPresent()) {
            throw new IllegalStateException("Video already in watchlist");
        }
        Watchlist item = Watchlist.builder()
                .userId(userId)
                .videoId(videoId)
                .build();
        return watchlistRepository.save(item);
    }

    @Transactional
    public void removeFromWatchlist(String userId, String videoId) {
        watchlistRepository.deleteByUserIdAndVideoId(userId, videoId);
    }

    // Viewing history operations
    public Page<ViewingHistory> getViewingHistory(String userId, Pageable pageable) {
        return historyRepository.findByUserIdOrderByWatchedAtDesc(userId, pageable);
    }

    public List<ViewingHistory> getRecentHistory(String userId) {
        return historyRepository.findTop10ByUserIdOrderByWatchedAtDesc(userId);
    }

    public ViewingHistory recordViewing(String userId, UserDto.ViewingEventRequest request) {
        ViewingHistory history = ViewingHistory.builder()
                .userId(userId)
                .videoId(request.getVideoId())
                .duration(request.getDuration())
                .completionPct(request.getCompletionPct())
                .watchedAt(LocalDateTime.now())
                .build();
        return historyRepository.save(history);
    }

    // Device operations
    public List<Device> getDevices(String userId) {
        return deviceRepository.findByUserIdOrderByLastActiveAtDesc(userId);
    }

    public Device registerDevice(String userId, UserDto.DeviceRequest request) {
        Device device = Device.builder()
                .userId(userId)
                .deviceType(request.getDeviceType())
                .deviceName(request.getDeviceName())
                .lastActiveAt(LocalDateTime.now())
                .build();
        return deviceRepository.save(device);
    }

    public long getWatchlistCount(String userId) {
        return watchlistRepository.countByUserId(userId);
    }
}
