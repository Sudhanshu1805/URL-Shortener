package com.sudhanshu.urlshortener.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sudhanshu.urlshortener.domain.ShortUrl;
import com.sudhanshu.urlshortener.dto.ShortUrlResponse;
import com.sudhanshu.urlshortener.dto.ShortUrlStatsResponse;
import com.sudhanshu.urlshortener.exception.ConflictException;
import com.sudhanshu.urlshortener.exception.NotFoundException;
import com.sudhanshu.urlshortener.repository.ShortUrlRepository;
import com.sudhanshu.urlshortener.util.Base62;
import com.sudhanshu.urlshortener.util.UrlNormalizer;
import java.time.OffsetDateTime;

@Service
public class ShortUrlServiceImpl implements ShortUrlService{
    private static final int SHORT_CODE_LENGTH = 7;
    private final ShortUrlRepository repo;

    public ShortUrlServiceImpl (ShortUrlRepository repo){
        this.repo = repo;
    }

    private static ShortUrlResponse toResponse(ShortUrl e) {
        return new ShortUrlResponse(
                e.getId().toString(),
                e.getOriginalUrl(),
                e.getShortCode(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }

    @Override
    @Transactional
    public ShortUrlResponse createOrReuse(String url){

        final String normalized = UrlNormalizer.normalize(url);

        var existing = repo.findActiveByNormalizedUrl(normalized);
        if(existing.isPresent()){
            return toResponse(existing.get());
        }
        int attempts = 0;
        while (attempts<5){
            attempts += 1;
            String code = Base62.randomCode(SHORT_CODE_LENGTH);
            OffsetDateTime now = OffsetDateTime.now();
            ShortUrl entity = new ShortUrl(code, url, normalized, now);
            try{
                entity = repo.saveAndFlush(entity);
                return toResponse(entity);
            } catch (org.springframework.dao.DataIntegrityViolationException ex){
                var nowExisting = repo.findActiveByNormalizedUrl(normalized);
                if (nowExisting.isPresent()) return toResponse(nowExisting.get());

                if (attempts>=5){
                    throw ex;
                }
            }
        }
        throw new IllegalArgumentException("Failed to generate unique shortcode after retries");
    }

    @Override
    @Transactional
    public ShortUrlResponse update(String code, String newUrl){
        var entity = repo.findActiveByCode(code).orElseThrow(()-> new NotFoundException("Short code not found"));
        String normalized = UrlNormalizer.normalize(newUrl);

        var existing = repo.findActiveByNormalizedUrl(normalized);
        if (existing.isPresent() && !existing.get().getId().equals(entity.getId())){
            throw new ConflictException("another short code already points to this URL");
        }
        entity.setOriginalUrl(newUrl);
        entity.setNormalizedUrl(normalized);
        entity.setUpdatedAt(OffsetDateTime.now());

        var saved = repo.save(entity);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String code){
        int updated = repo.softDeleteByCode(code, OffsetDateTime.now());
        if (updated==0){
            throw new NotFoundException("Short Code doesnt exist");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ShortUrlStatsResponse stats(String code){
        var entity = repo.findActiveByCode(code).orElseThrow(() -> new NotFoundException("Short code doesnt exist"));
        return new ShortUrlStatsResponse(
                entity.getId().toString(),
                entity.getOriginalUrl(),
                entity.getShortCode(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getAccessCount()
        );
    }

    @Override
    @Transactional
    public String resolveForRedirect(String code){
        var entity = repo.findActiveByCode(code).orElseThrow(() -> new NotFoundException("Short code doesnt exist"));
        int updated = repo.incrementAccessCount(code);
        if (updated == 0){
            throw new NotFoundException("Short code not found");
        }
        return entity.getOriginalUrl();
    }

    @Override
    @Transactional(readOnly = true)
    public ShortUrlResponse getByCode(String code){
        var entity = repo.findActiveByCode(code).orElseThrow(()->new NotFoundException("Short code doesnt exist"));
        return toResponse(entity);
    }
}
