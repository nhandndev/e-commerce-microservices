package com.example.shopcore.media.storage;

public interface MediaStorage {

    void uploadFile(String objectKey, byte[] fileBytes, String contentType);

    byte[] readFile(String objectKey);

    void deleteFile(String objectKey);
}