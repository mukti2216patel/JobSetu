package com.jobsetu.profileservice.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket.name}")
    private String bucketName;

    public String uploadFile(MultipartFile file , String folderPath)
    {
        try{
            String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String s3Key = folderPath + "/" + filename;
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest , RequestBody.fromBytes(file.getBytes()));
            return s3Key;
        }
        catch (Exception ex)
        {
            throw new RuntimeException("Failed to upload file to S3", ex);
        }
    }

}
