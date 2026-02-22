package com.sudhanshu.urlshortener.dto;
import java.time.OffsetDateTime;

public record ShortUrlResponse(
        String id,
        String url,
        String shortCode,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
){}
