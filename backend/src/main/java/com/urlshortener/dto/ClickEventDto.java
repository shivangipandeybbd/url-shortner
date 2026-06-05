package com.urlshortener.dto;

import lombok.Builder;
import lombok.Data;
import java.time.Instant;
import java.util.UUID;

@Data @Builder
public class ClickEventDto {
    private String shortCode;
    private Instant timestamp;
    private String ipHash;
    private String userAgent;
    private String referer;
    private String country;
    private UUID eventUuid;
}
