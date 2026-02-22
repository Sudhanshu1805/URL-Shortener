package com.sudhanshu.urlshortener.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateShortUrlRequest (
    @NotBlank(message = "url is required")
    @Size(max = 2048, message = "url is too long (max 2048)")
    String url
){}
