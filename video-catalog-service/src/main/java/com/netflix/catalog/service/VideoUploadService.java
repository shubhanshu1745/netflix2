package com.netflix.catalog.service;

import com.netflix.catalog.dto.AdminVideoDto;
import com.netflix.catalog.dto.VideoUploadDto;
import com.netflix.catalog.entity.Video;
import com.netflix.catalog.repository.VideoRepository;
import com.netflix.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Service for handling video file uploads.
 * Validates file types and sizes, stores files temporarily, and triggers processing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VideoUploadService {

    private final VideoRepository videoRepository;
    private final AdminVideoService adminVideoService;

    @Value("${video.upload.path:./uploads}")
    private String uploadPath;

    @Value("${video.upload.max-size:5368709120}") // 5GB default
    private long maxVideoSize;

    @Value("${video.upload.max-thumbnail-size:10485760}") // 10MB default
    private long maxThumbnailSize;

    private static final List<String> ALLOWED_VIDEO_TYPES = Arrays.asList(
            "video/mp4", "video/mpeg", "video/quicktime", "video/x-msvideo", "video/webm"
    );

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );


    /**
     * Upload video with metadata, video file, and thumbnail.
     */
    @Transactional
    public VideoUploadDto.UploadResponse uploadVideo(
            VideoUploadDto.UploadRequest metadata,
            MultipartFile videoFile,
            MultipartFile thumbnailFile) throws IOException {
        
        // Validate files
        validateVideoFile(videoFile);
        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            validateThumbnailFile(thumbnailFile);
        }

        // Generate unique upload ID
        String uploadId = UUID.randomUUID().toString();
        
        // Create upload directory
        Path uploadDir = Paths.get(uploadPath, uploadId);
        Files.createDirectories(uploadDir);

        // Save video file
        String videoFileName = "video_" + System.currentTimeMillis() + getFileExtension(videoFile.getOriginalFilename());
        Path videoFilePath = uploadDir.resolve(videoFileName);
        Files.copy(videoFile.getInputStream(), videoFilePath, StandardCopyOption.REPLACE_EXISTING);
        log.info("Saved video file: {}", videoFilePath);

        // Save thumbnail file
        String thumbnailUrl = null;
        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            String thumbnailFileName = "thumbnail_" + System.currentTimeMillis() + getFileExtension(thumbnailFile.getOriginalFilename());
            Path thumbnailFilePath = uploadDir.resolve(thumbnailFileName);
            Files.copy(thumbnailFile.getInputStream(), thumbnailFilePath, StandardCopyOption.REPLACE_EXISTING);
            thumbnailUrl = "/uploads/" + uploadId + "/" + thumbnailFileName;
            log.info("Saved thumbnail file: {}", thumbnailFilePath);
        }

        // Create video record in database
        AdminVideoDto.CreateRequest createRequest = AdminVideoDto.CreateRequest.builder()
                .title(metadata.getTitle())
                .description(metadata.getDescription())
                .type(metadata.getType())
                .releaseYear(metadata.getReleaseYear())
                .duration(metadata.getDuration())
                .maturityRating(metadata.getMaturityRating())
                .genres(metadata.getGenres())
                .cast(metadata.getCast())
                .director(metadata.getDirector())
                .thumbnailUrl(thumbnailUrl)
                .build();

        AdminVideoDto.VideoResponse video = adminVideoService.createVideo(createRequest);
        
        // Update processing status to UPLOADING
        adminVideoService.updateProcessingStatus(video.getId(), "UPLOADING");

        log.info("Video upload initiated - videoId: {}, uploadId: {}", video.getId(), uploadId);

        return VideoUploadDto.UploadResponse.builder()
                .videoId(video.getId())
                .uploadId(uploadId)
                .status("UPLOADING")
                .message("Video uploaded successfully. Processing will begin shortly.")
                .thumbnailUrl(thumbnailUrl)
                .videoFileUrl("/uploads/" + uploadId + "/" + videoFileName)
                .build();
    }


    /**
     * Get processing status for a video.
     */
    public VideoUploadDto.ProcessingStatus getProcessingStatus(String videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));
        
        return VideoUploadDto.ProcessingStatus.builder()
                .videoId(video.getId())
                .status(video.getProcessingStatus())
                .progress(calculateProgress(video.getProcessingStatus()))
                .hlsManifestUrl(video.getHlsUrl())
                .build();
    }

    private int calculateProgress(String status) {
        return switch (status) {
            case "PENDING" -> 0;
            case "UPLOADING" -> 25;
            case "PROCESSING" -> 50;
            case "COMPLETED" -> 100;
            case "FAILED" -> 0;
            default -> 0;
        };
    }

    private void validateVideoFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Video file is required");
        }
        if (file.getSize() > maxVideoSize) {
            throw new IllegalArgumentException("Video file size exceeds maximum allowed size of " + (maxVideoSize / 1024 / 1024) + "MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_VIDEO_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Invalid video file type. Allowed types: " + ALLOWED_VIDEO_TYPES);
        }
    }

    private void validateThumbnailFile(MultipartFile file) {
        if (file.getSize() > maxThumbnailSize) {
            throw new IllegalArgumentException("Thumbnail file size exceeds maximum allowed size of " + (maxThumbnailSize / 1024 / 1024) + "MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Invalid thumbnail file type. Allowed types: " + ALLOWED_IMAGE_TYPES);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
