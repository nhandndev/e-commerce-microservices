package com.example.shopcore.media.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MediaContentResponse {
    private byte[] content;
    private String contentType;
}
