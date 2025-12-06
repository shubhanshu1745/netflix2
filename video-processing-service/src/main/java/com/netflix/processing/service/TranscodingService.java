package com.netflix.processing.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Mock transcoding service for learning purposes.
 * In production, this would use FFmpeg for actual transcoding.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TranscodingService {

    private static final List<String> QUALITIES = Arrays.asList("240p", "480p", "720p", "1080p");
    private final MinioService minioService;

    public void transcodeVideo(String videoId, String rawFileUrl) throws Exception {
        log.info("Starting transcoding for video: {}", videoId);
        
        // Generate mock HLS master manifest
        String masterManifest = generateMasterManifest(videoId);
        minioService.storeHlsFile(videoId, "master.m3u8", 
                new ByteArrayInputStream(masterManifest.getBytes(StandardCharsets.UTF_8)),
                masterManifest.length());

        // Generate mock quality-specific playlists
        for (String quality : QUALITIES) {
            String playlist = generateQualityPlaylist(videoId, quality);
            minioService.storeHlsFile(videoId, quality + "/playlist.m3u8",
                    new ByteArrayInputStream(playlist.getBytes(StandardCharsets.UTF_8)),
                    playlist.length());
            log.info("Generated {} playlist for video: {}", quality, videoId);
        }
        
        log.info("Transcoding completed for video: {}", videoId);
    }

    private String generateMasterManifest(String videoId) {
        StringBuilder sb = new StringBuilder();
        sb.append("#EXTM3U\n");
        sb.append("#EXT-X-VERSION:3\n");
        sb.append("#EXT-X-STREAM-INF:BANDWIDTH=400000,RESOLUTION=426x240\n240p/playlist.m3u8\n");
        sb.append("#EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=854x480\n480p/playlist.m3u8\n");
        sb.append("#EXT-X-STREAM-INF:BANDWIDTH=2000000,RESOLUTION=1280x720\n720p/playlist.m3u8\n");
        sb.append("#EXT-X-STREAM-INF:BANDWIDTH=4000000,RESOLUTION=1920x1080\n1080p/playlist.m3u8\n");
        return sb.toString();
    }

    private String generateQualityPlaylist(String videoId, String quality) {
        StringBuilder sb = new StringBuilder();
        sb.append("#EXTM3U\n");
        sb.append("#EXT-X-VERSION:3\n");
        sb.append("#EXT-X-TARGETDURATION:10\n");
        sb.append("#EXT-X-MEDIA-SEQUENCE:0\n");
        // Mock segments
        for (int i = 0; i < 10; i++) {
            sb.append("#EXTINF:10.0,\n");
            sb.append(String.format("segment_%d.ts\n", i));
        }
        sb.append("#EXT-X-ENDLIST\n");
        return sb.toString();
    }

    public List<String> generateThumbnails(String videoId) throws Exception {
        log.info("Generating thumbnails for video: {}", videoId);
        List<String> thumbnailNames = Arrays.asList("thumb_10.jpg", "thumb_30.jpg", "thumb_50.jpg");
        
        // Generate mock placeholder thumbnails
        byte[] placeholderImage = createPlaceholderImage();
        for (String name : thumbnailNames) {
            minioService.storeThumbnail(videoId, name,
                    new ByteArrayInputStream(placeholderImage), placeholderImage.length);
        }
        
        return thumbnailNames.stream()
                .map(name -> minioService.getThumbnailUrl(videoId, name))
                .toList();
    }

    private byte[] createPlaceholderImage() {
        // Return a minimal valid JPEG placeholder (1x1 pixel)
        return new byte[]{
            (byte)0xFF, (byte)0xD8, (byte)0xFF, (byte)0xE0, 0x00, 0x10, 0x4A, 0x46,
            0x49, 0x46, 0x00, 0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00,
            (byte)0xFF, (byte)0xDB, 0x00, 0x43, 0x00, 0x08, 0x06, 0x06, 0x07, 0x06,
            0x05, 0x08, 0x07, 0x07, 0x07, 0x09, 0x09, 0x08, 0x0A, 0x0C, 0x14, 0x0D,
            0x0C, 0x0B, 0x0B, 0x0C, 0x19, 0x12, 0x13, 0x0F, 0x14, 0x1D, 0x1A, 0x1F,
            0x1E, 0x1D, 0x1A, 0x1C, 0x1C, 0x20, 0x24, 0x2E, 0x27, 0x20, 0x22, 0x2C,
            0x23, 0x1C, 0x1C, 0x28, 0x37, 0x29, 0x2C, 0x30, 0x31, 0x34, 0x34, 0x34,
            0x1F, 0x27, 0x39, 0x3D, 0x38, 0x32, 0x3C, 0x2E, 0x33, 0x34, 0x32,
            (byte)0xFF, (byte)0xC0, 0x00, 0x0B, 0x08, 0x00, 0x01, 0x00, 0x01, 0x01,
            0x01, 0x11, 0x00, (byte)0xFF, (byte)0xC4, 0x00, 0x1F, 0x00, 0x00, 0x01,
            0x05, 0x01, 0x01, 0x01, 0x01, 0x01, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09,
            0x0A, 0x0B, (byte)0xFF, (byte)0xC4, 0x00, (byte)0xB5, 0x10, 0x00, 0x02,
            (byte)0xFF, (byte)0xD9
        };
    }

    public List<String> getQualities() {
        return QUALITIES;
    }
}
