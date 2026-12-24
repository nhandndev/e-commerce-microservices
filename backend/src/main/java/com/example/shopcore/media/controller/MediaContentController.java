package com.example.shopcore.media.controller;

import java.util.UUID;

import com.example.shopcore.media.dto.response.MediaContentResponse;
import com.example.shopcore.media.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/media")
public class MediaContentController {
    private final MediaService mediaService;

    @GetMapping("/{mediaId}/content")
    public ResponseEntity<byte[]> readProductImage(@PathVariable UUID mediaId) {
        MediaContentResponse image = mediaService.readProductImage(mediaId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getContent());
    }
}
