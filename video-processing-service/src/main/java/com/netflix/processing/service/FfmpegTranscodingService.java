package com.netflix.processing.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FFmpeg-based transcoding service for video processing.
 * Transcodes videos into multiple quality levels and generates HLS manifests.
 * 
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FfmpegTranscodingService {

    private final MinioService minioService;
    
    @Value("${ffmpeg.path:ffmpeg}")
    private String ffmpegPath;
    
    @Value("${ffmpeg.timeout:3600}")
    private int ffmpegTimeoutSeconds;
    
    @Value("${processing.temp-dir:${java.io.tmpdir}/video-processing}")
    private String tempDir;
    
    // Quality profiles: resolution, video bitrate, audio bitrate
    private static final Map<String, QualityProfile> QUALITY_PROFILES = Map.of(
        "240p", new QualityProfile(426, 240, "400k", "64k"),
        "480p", new QualityProfile(854, 480, "800k", "96k"),
        "720p", new QualityProfile(1280, 720, "2000k", "128k"),
        "1080p", new QualityProfile(1920, 1080, "4000k", "192k")
    );
    
    private static final List<String> QUALITIES = Arrays.asList("240p", "480p", "720p", "1080p");
    
    /**
     * Transcode video to multiple quality levels using FFmpeg (Requirements: 6.1, 6.2)
     */
    public void transcodeVideo(String videoId, String inputUrl, Consumer<Integer> progressCallback) throws Exception {
        log.info("Starting FFmpeg transcoding for video: {}", videoId);
        
        Path workDir = createWorkDirectory(videoId);
        Path inputFile = downloadInputFile(inputUrl, workDir);
        
        try {
            // Get video duration for progress calculation
            double duration = getVideoDuration(inputFile);
            
            // Transcode to each quality level
            for (int i = 0; i < QUALITIES.size(); i++) {
                String quality = QUALITIES.get(i);
                int baseProgress = (i * 100) / QUALITIES.size();
                
                transcodeToQuality(videoId, inputFile, workDir, quality, duration, progress -> {
                    int totalProgress = baseProgress + (progress / QUALITIES.size());
                    progressCallback.accept(Math.min(totalProgress, 95));
                });
            }
            
            // Generate master manifest (Requirements: 6.2)
            generateMasterManifest(videoId, workDir);
            
            // Upload all files to MinIO
            uploadHlsFiles(videoId, workDir);
            
            progressCallback.accept(100);
            log.info("FFmpeg transcoding completed for video: {}", videoId);
            
        } finally {
            // Cleanup temp files
            cleanupWorkDirectory(workDir);
        }
    }

    
    /**
     * Transcode to a specific quality level
     */
    private void transcodeToQuality(String videoId, Path inputFile, Path workDir, 
                                     String quality, double duration, Consumer<Integer> progressCallback) throws Exception {
        QualityProfile profile = QUALITY_PROFILES.get(quality);
        Path outputDir = workDir.resolve(quality);
        Files.createDirectories(outputDir);
        
        String outputPattern = outputDir.resolve("segment_%03d.ts").toString();
        String playlistPath = outputDir.resolve("playlist.m3u8").toString();
        
        // FFmpeg command for HLS transcoding
        List<String> command = Arrays.asList(
            ffmpegPath,
            "-i", inputFile.toString(),
            "-vf", String.format("scale=%d:%d", profile.width, profile.height),
            "-c:v", "libx264",
            "-preset", "fast",
            "-b:v", profile.videoBitrate,
            "-c:a", "aac",
            "-b:a", profile.audioBitrate,
            "-f", "hls",
            "-hls_time", "10",
            "-hls_list_size", "0",
            "-hls_segment_filename", outputPattern,
            "-progress", "pipe:1",
            "-y",
            playlistPath
        );
        
        log.info("Executing FFmpeg for {} quality: {}", quality, String.join(" ", command));
        
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        
        // Parse progress from FFmpeg output (Requirements: 6.4)
        parseFFmpegProgress(process.getInputStream(), duration, progressCallback);
        
        boolean completed = process.waitFor(ffmpegTimeoutSeconds, TimeUnit.SECONDS);
        
        if (!completed) {
            process.destroyForcibly();
            throw new RuntimeException("FFmpeg transcoding timed out for quality: " + quality);
        }
        
        if (process.exitValue() != 0) {
            throw new RuntimeException("FFmpeg transcoding failed for quality: " + quality + 
                                       ", exit code: " + process.exitValue());
        }
        
        log.info("Completed transcoding {} quality for video: {}", quality, videoId);
    }
    
    /**
     * Parse FFmpeg progress output (Requirements: 6.4)
     */
    private void parseFFmpegProgress(InputStream inputStream, double duration, Consumer<Integer> progressCallback) {
        Pattern timePattern = Pattern.compile("out_time_ms=(\\d+)");
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher matcher = timePattern.matcher(line);
                if (matcher.find()) {
                    long timeMs = Long.parseLong(matcher.group(1));
                    double timeSeconds = timeMs / 1000000.0;
                    int progress = (int) Math.min(100, (timeSeconds / duration) * 100);
                    progressCallback.accept(progress);
                }
            }
        } catch (IOException e) {
            log.warn("Error parsing FFmpeg progress: {}", e.getMessage());
        }
    }
    
    /**
     * Get video duration using FFprobe
     */
    private double getVideoDuration(Path inputFile) throws Exception {
        List<String> command = Arrays.asList(
            ffmpegPath.replace("ffmpeg", "ffprobe"),
            "-v", "error",
            "-show_entries", "format=duration",
            "-of", "default=noprint_wrappers=1:nokey=1",
            inputFile.toString()
        );
        
        ProcessBuilder pb = new ProcessBuilder(command);
        Process process = pb.start();
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line = reader.readLine();
            process.waitFor(30, TimeUnit.SECONDS);
            return line != null ? Double.parseDouble(line.trim()) : 0;
        }
    }
    
    /**
     * Generate thumbnails at specific timestamps (Requirements: 6.3)
     */
    public List<String> generateThumbnails(String videoId, String inputUrl) throws Exception {
        log.info("Generating thumbnails for video: {}", videoId);
        
        Path workDir = createWorkDirectory(videoId + "-thumbs");
        Path inputFile = downloadInputFile(inputUrl, workDir);
        
        try {
            double duration = getVideoDuration(inputFile);
            List<String> thumbnailUrls = new ArrayList<>();
            
            // Generate thumbnails at 10%, 30%, 50% of duration
            double[] positions = {0.10, 0.30, 0.50};
            
            for (double position : positions) {
                double timestamp = duration * position;
                String thumbName = String.format("thumb_%d.jpg", (int)(position * 100));
                Path thumbPath = workDir.resolve(thumbName);
                
                List<String> command = Arrays.asList(
                    ffmpegPath,
                    "-ss", String.valueOf(timestamp),
                    "-i", inputFile.toString(),
                    "-vframes", "1",
                    "-vf", "scale=640:-1",
                    "-y",
                    thumbPath.toString()
                );
                
                ProcessBuilder pb = new ProcessBuilder(command);
                Process process = pb.start();
                process.waitFor(60, TimeUnit.SECONDS);
                
                if (process.exitValue() == 0 && Files.exists(thumbPath)) {
                    // Upload to MinIO
                    try (InputStream is = Files.newInputStream(thumbPath)) {
                        minioService.storeThumbnail(videoId, thumbName, is, Files.size(thumbPath));
                    }
                    thumbnailUrls.add(minioService.getThumbnailUrl(videoId, thumbName));
                }
            }
            
            return thumbnailUrls;
            
        } finally {
            cleanupWorkDirectory(workDir);
        }
    }

    
    /**
     * Generate HLS master manifest (Requirements: 6.2)
     */
    private void generateMasterManifest(String videoId, Path workDir) throws IOException {
        StringBuilder manifest = new StringBuilder();
        manifest.append("#EXTM3U\n");
        manifest.append("#EXT-X-VERSION:3\n");
        
        for (String quality : QUALITIES) {
            QualityProfile profile = QUALITY_PROFILES.get(quality);
            int bandwidth = Integer.parseInt(profile.videoBitrate.replace("k", "")) * 1000;
            
            manifest.append(String.format("#EXT-X-STREAM-INF:BANDWIDTH=%d,RESOLUTION=%dx%d\n",
                bandwidth, profile.width, profile.height));
            manifest.append(quality).append("/playlist.m3u8\n");
        }
        
        Path masterPath = workDir.resolve("master.m3u8");
        Files.writeString(masterPath, manifest.toString());
        log.info("Generated master manifest for video: {}", videoId);
    }
    
    /**
     * Upload all HLS files to MinIO storage
     */
    private void uploadHlsFiles(String videoId, Path workDir) throws Exception {
        // Upload master manifest
        Path masterPath = workDir.resolve("master.m3u8");
        if (Files.exists(masterPath)) {
            try (InputStream is = Files.newInputStream(masterPath)) {
                minioService.storeHlsFile(videoId, "master.m3u8", is, Files.size(masterPath));
            }
        }
        
        // Upload quality-specific files
        for (String quality : QUALITIES) {
            Path qualityDir = workDir.resolve(quality);
            if (Files.exists(qualityDir)) {
                try (var files = Files.list(qualityDir)) {
                    for (Path file : files.toList()) {
                        String fileName = quality + "/" + file.getFileName().toString();
                        try (InputStream is = Files.newInputStream(file)) {
                            minioService.storeHlsFile(videoId, fileName, is, Files.size(file));
                        }
                    }
                }
            }
        }
        
        log.info("Uploaded all HLS files for video: {}", videoId);
    }
    
    /**
     * Create temporary work directory
     */
    private Path createWorkDirectory(String videoId) throws IOException {
        Path workDir = Paths.get(tempDir, videoId);
        Files.createDirectories(workDir);
        return workDir;
    }
    
    /**
     * Download input file from URL to local temp directory
     */
    private Path downloadInputFile(String inputUrl, Path workDir) throws Exception {
        Path inputFile = workDir.resolve("input.mp4");
        
        // If it's a MinIO URL, download from MinIO
        if (inputUrl.startsWith("http")) {
            try (InputStream is = new java.net.URL(inputUrl).openStream()) {
                Files.copy(is, inputFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } else {
            // Local file path
            Files.copy(Paths.get(inputUrl), inputFile, StandardCopyOption.REPLACE_EXISTING);
        }
        
        return inputFile;
    }
    
    /**
     * Cleanup temporary work directory (Requirements: 6.5)
     */
    private void cleanupWorkDirectory(Path workDir) {
        try {
            if (Files.exists(workDir)) {
                try (var walk = Files.walk(workDir)) {
                    walk.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                log.warn("Failed to delete temp file: {}", path);
                            }
                        });
                }
            }
        } catch (IOException e) {
            log.warn("Failed to cleanup work directory: {}", workDir);
        }
    }
    
    public List<String> getQualities() {
        return QUALITIES;
    }
    
    /**
     * Quality profile configuration
     */
    private record QualityProfile(int width, int height, String videoBitrate, String audioBitrate) {}
}
