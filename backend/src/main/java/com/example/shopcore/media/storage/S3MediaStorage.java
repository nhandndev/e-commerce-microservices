package com.example.shopcore.media.storage;

import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
@Slf4j
public class S3MediaStorage implements MediaStorage {
    private final S3Client s3Client;
    private final String bucketName;

    public S3MediaStorage(@Value("${SHOPCORE_MEDIA_S3_BUCKET}") String bucketName,
                          @Value("${AWS_REGION}") String region) {
        this.s3Client = S3Client.builder().region(Region.of(region)).build();
        this.bucketName = bucketName;
    }

    @Override
    public void uploadFile(String objectKey, byte[] fileBytes, String contentType) {
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(fileBytes));
        } catch (Exception exception) {
            log.error("Could not upload product image to S3: {}", exception.toString());
            throw new AppException(ErrorCode.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public byte[] readFile(String objectKey) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();
            return s3Client.getObjectAsBytes(request).asByteArray();
        } catch (Exception exception) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }
    }
        @Override
        public void deleteFile (String objectKey){
            try {
                DeleteObjectRequest request = DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(objectKey)
                        .build();

                s3Client.deleteObject(request);
            } catch (Exception exception) {
                throw new AppException(ErrorCode.SERVICE_UNAVAILABLE);
            }
        }
    }
