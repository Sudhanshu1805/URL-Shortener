package com.sudhanshu.urlshortener.service;
import com.sudhanshu.urlshortener.dto.ShortUrlResponse;
import com.sudhanshu.urlshortener.dto.CreateShortUrlRequest;
import com.sudhanshu.urlshortener.dto.ShortUrlStatsResponse;

public interface ShortUrlService {
    ShortUrlResponse createOrReuse(String url);
    ShortUrlResponse getByCode(String code);
    ShortUrlResponse update(String code, String newUrl);
    void delete(String code);
    ShortUrlStatsResponse stats(String code);
    String resolveForRedirect(String code);
}
