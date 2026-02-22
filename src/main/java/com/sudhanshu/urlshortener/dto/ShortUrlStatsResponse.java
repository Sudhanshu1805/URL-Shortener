package com.sudhanshu.urlshortener.dto;
import java.time.OffsetDateTime;

public record ShortUrlStatsResponse(
        String id,
        String url,
        String shortCode,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        long accessCount
){}
