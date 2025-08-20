package com.muse_eum.app.photobook.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3Uploader {
    private final S3Client s3Client;
    @Value("${cloud.aws.s3.bucket}")
    private String bucket;
    @Value("${cloud.aws.s3.region.static}")
    private String region;

    public String upload(MultipartFile file, String dirName) throws IOException {
        String originalName = file.getOriginalFilename().replaceAll("\\s", "_");
        String uuid = UUID.randomUUID().toString();
        String uniqueFileName = uuid + "_" + originalName;

        String fileName = dirName + "/" + uniqueFileName;

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(fileName)
                .contentType(file.getContentType())
                .build();
        log.info("Content-Type: {}", file.getContentType());
        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
        return getFileUrl(fileName);
    }

    public String upload(byte[] fileBytes, String originalName, String contentType, String dirName) throws IOException {
        String uuid = UUID.randomUUID().toString();
        String uniqueFileName = uuid + "_" + originalName.replaceAll("\\s", "_");

        String fileName = dirName + "/" + uniqueFileName;

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(fileName)
                .contentType(contentType)
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(fileBytes));
        return getFileUrl(fileName);
    }

    public void delete(String fileUrl) {
        log.info("delete {}", fileUrl);
        String fileName = extractFileNameFromUrl(fileUrl);
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(fileName)
                .build();
        s3Client.deleteObject(deleteObjectRequest);
    }

    public String update(String oldFileUrl, MultipartFile newFile, String dirName) throws IOException {
        delete(oldFileUrl);
        return upload(newFile, dirName);
    }

    private String getFileUrl(String fileName) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucket, region, fileName);
    }

    private String extractFileNameFromUrl(String fileUrl) {
        String baseUrl = String.format("https://%s.s3.%s.amazonaws.com", bucket, region);
        return fileUrl.replace(baseUrl + "/", "");
    }

    public String getImageType(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (!originalFilename.contains(".")) {
            return null;
        }

        String fileNameExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();

        String[] imageExtensions = {
                ".jpeg", ".jpg", ".png", ".bmp", ".tiff", ".tif", ".webp", ".heif", ".svg", ".ico"
        };

        String animatedImageExtension = ".gif";

        String[] videoExtensions = {
                ".mp4", ".mov", ".avi", ".wmv", ".flv", ".mkv", ".webm", ".mpeg", ".mpg", ".3gp", ".ogg", ".ogv",
                ".mts",
                ".ts", ".m4v"
        };
        for (String ext : imageExtensions) {
            if (ext.equals(fileNameExtension)) {
                return "IMAGE";
            }
        }

        if (animatedImageExtension.equals(fileNameExtension)) {
            return "GIF";
        }

        for (String ext : videoExtensions) {
            if (ext.equals(fileNameExtension)) {
                return "VIDEO";
            }
        }

        return null;
    }

    public double getVideoDurationFromMultipart(MultipartFile file) throws IOException {
        // 1. MultipartFile → 임시 파일로 저장
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        File tempFile = File.createTempFile("upload-", "." + ext);
        file.transferTo(tempFile);
        log.info("tempFile : {}", tempFile);
        // 2. ffprobe 실행
        double duration = getVideoDurationInSeconds(tempFile);
        log.info("duration : {}", duration);
        // 3. 임시 파일 삭제
        tempFile.delete();

        return duration;
    }
    @Value("${media.ffprobe.path}")
    private String ffprobePath;
    public double getVideoDurationInSeconds(File videoFile) throws IOException {
        log.info("ffprobePath : {}", ffprobePath);
        ProcessBuilder pb = new ProcessBuilder(
                ffprobePath,
//                "ffprobe",
                "-v", "error",
                "-show_entries", "format=duration",
                "-of", "default=noprint_wrappers=1:nokey=1",
                videoFile.getAbsolutePath()
        );

        Process process = pb.start();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line = reader.readLine();
            return line != null ? Double.parseDouble(line.trim()) : 0.0;
        } catch (Exception e) {
            throw new IOException("ffprobe 실행 실패", e);
        }
    }

}
