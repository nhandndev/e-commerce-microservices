package com.example.shopcore.media.controller;

import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.media.dto.response.ProductMediaResponse;
import com.example.shopcore.media.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/products")
public class MediaController {
    private final MediaService mediaService;

    @PostMapping("/{productId}/media")
    public ResponseEntity<ApiResponse<List<ProductMediaResponse>>> uploadProductImages(
            @PathVariable UUID productId,
            @RequestParam("files") List<MultipartFile> files) {

        List<ProductMediaResponse> savedImages = mediaService.uploadProductImages(productId, files);

        ApiResponse<List<ProductMediaResponse>> response = ApiResponse.<List<ProductMediaResponse>>builder()
                .success(true)
                .message("Product images uploaded.")
                .data(savedImages)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{productId}/media/{mediaId}/primary")
    public ResponseEntity<ApiResponse<ProductMediaResponse>> updatePrimaryProductImage(
            @PathVariable UUID productId,
            @PathVariable UUID mediaId) {

        ProductMediaResponse updatedImage = mediaService.updatePrimaryProductImage(productId, mediaId);

        ApiResponse<ProductMediaResponse> response = ApiResponse.<ProductMediaResponse>builder()
                .success(true)
                .message("Product primary image updated.")
                .data(updatedImage)
                .build();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{productId}/media/{mediaId}")
    public ResponseEntity<ApiResponse<Void>> deleteProductImage(
            @PathVariable UUID productId,
            @PathVariable UUID mediaId) {

        mediaService.deleteProductImage(productId, mediaId);

        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Product image deleted.")
                .build();

        return ResponseEntity.ok(response);
    }
}
