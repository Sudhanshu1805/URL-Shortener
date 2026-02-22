package com.sudhanshu.urlshortener.dto;

public record ErrorResponse(
        String error,
        String message,
        String traceId
){}
