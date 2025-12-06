package com.netflix.user.controller;

import com.netflix.common.dto.ApiResponse;
import com.netflix.user.dto.UserDto;
import com.netflix.user.entity.Device;
import com.netflix.user.entity.UserProfile;
import com.netflix.user.entity.ViewingHistory;
import com.netflix.user.entity.Watchlist;
import com.netflix.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Profile endpoints
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserProfile> createProfile(@RequestBody UserDto.CreateProfileRequest request) {
        return ApiResponse.success(userService.createProfile(request), "Profile created");
    }

    @GetMapping("/{userId}")
    public ApiResponse<UserProfile> getProfile(@PathVariable String userId) {
        return ApiResponse.success(userService.getProfile(userId), "Profile found");
    }

    @PutMapping("/{userId}")
    public ApiResponse<UserProfile> updateProfile(
            @PathVariable String userId,
            @RequestBody UserDto.UpdateProfileRequest request) {
        return ApiResponse.success(userService.updateProfile(userId, request), "Profile updated");
    }

    // Watchlist endpoints
    @GetMapping("/{userId}/watchlist")
    public ApiResponse<List<Watchlist>> getWatchlist(@PathVariable String userId) {
        return ApiResponse.success(userService.getWatchlist(userId), "Watchlist retrieved");
    }

    @PostMapping("/{userId}/watchlist")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Watchlist> addToWatchlist(
            @PathVariable String userId,
            @RequestBody UserDto.WatchlistRequest request) {
        return ApiResponse.success(userService.addToWatchlist(userId, request.getVideoId()), "Added to watchlist");
    }

    @DeleteMapping("/{userId}/watchlist/{videoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFromWatchlist(@PathVariable String userId, @PathVariable String videoId) {
        userService.removeFromWatchlist(userId, videoId);
    }

    // Viewing history endpoints
    @GetMapping("/{userId}/history")
    public ApiResponse<Page<ViewingHistory>> getViewingHistory(
            @PathVariable String userId,
            Pageable pageable) {
        return ApiResponse.success(userService.getViewingHistory(userId, pageable), "History retrieved");
    }

    @PostMapping("/{userId}/history")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ViewingHistory> recordViewing(
            @PathVariable String userId,
            @RequestBody UserDto.ViewingEventRequest request) {
        return ApiResponse.success(userService.recordViewing(userId, request), "Viewing recorded");
    }

    // Device endpoints
    @GetMapping("/{userId}/devices")
    public ApiResponse<List<Device>> getDevices(@PathVariable String userId) {
        return ApiResponse.success(userService.getDevices(userId), "Devices retrieved");
    }

    @PostMapping("/{userId}/devices")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Device> registerDevice(
            @PathVariable String userId,
            @RequestBody UserDto.DeviceRequest request) {
        return ApiResponse.success(userService.registerDevice(userId, request), "Device registered");
    }
}
