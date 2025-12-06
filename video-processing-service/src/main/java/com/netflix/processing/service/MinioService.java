package com.netflix.processing.service;

import io.minio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioService {

    private static final String RAW_VIDEOS_BUCKET = "raw-videos";
    private static final String HLS_VIDEOS_BUCKET = "hls-videos";
    private static final String THUMBNAILS_BUCKET = "thumbnails";

    private final MinioClient minioClient;

    public String uploadRawVideo(MultipartFile file) throws Exception {
        ensureBucketExists(RAW_VIDEOS_BUCKET);
        String objectName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(RAW_VIDEOS_BUCKET)
                .object(objectName)
                .stream(file.getInputStream(), file.getSize(), -1)
                .contentType(file.getContentType())
                .build());
        log.info("Uploaded raw video: {}", objectName);
        return objectName;
    }

    public void storeHlsFile(String videoId, String fileName, InputStream content, long size) throws Exception {
        ensureBucketExists(HLS_VIDEOS_BUCKET);
        String objectName = videoId + "/" + fileName;
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(HLS_VIDEOS_BUCKET)
                .object(objectName)
                .stream(content, size, -1)
                .build());
    }

    public void storeThumbnail(String videoId, String fileName, InputStream content, long size) throws Exception {
        ensureBucketExists(THUMBNAILS_BUCKET);
        String objectName = videoId + "/" + fileName;
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(THUMBNAILS_BUCKET)
                .object(objectName)
                .stream(content, size, -1)
                .contentType("image/jpeg")
                .build());
    }

    public String getHlsUrl(String videoId) {
        return String.format("http://localhost:9000/%s/%s/master.m3u8", HLS_VIDEOS_BUCKET, videoId);
    }

    public String getThumbnailUrl(String videoId, String fileName) {
        return String.format("http://localhost:9000/%s/%s/%s", THUMBNAILS_BUCKET, videoId, fileName);
    }

    private void ensureBucketExists(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
            log.info("Created bucket: {}", bucketName);
        }
    }
}
