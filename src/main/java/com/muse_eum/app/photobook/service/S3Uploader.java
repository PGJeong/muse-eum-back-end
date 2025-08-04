package com.muse_eum.app.photobook.service;

import com.muse_eum.app.common.enums.ImageType;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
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
        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
        return getFileUrl(fileName);
    }

    public void delete(String fileUrl) {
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
        return fileUrl.replace(baseUrl, "");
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

}
