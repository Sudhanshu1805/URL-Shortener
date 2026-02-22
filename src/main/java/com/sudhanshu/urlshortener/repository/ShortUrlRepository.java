package com.sudhanshu.urlshortener.repository;

import com.sudhanshu.urlshortener.domain.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.Optional;


public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    @Query("select s from ShortUrl s where s.shortCode = :code and s.deletedAt is null")
    Optional<ShortUrl> findActiveByCode(String code);

    @Query("select s from ShortUrl s where s.normalizedUrl = :normalized and s.deletedAt is null")
    Optional<ShortUrl> findActiveByNormalizedUrl(String normalized);

    @Modifying
    @Query("update ShortUrl s set s.deletedAt = :ts, s.updatedAt = :ts where s.shortCode = :code and s.deletedAt is null")
    int softDeleteByCode(String code, OffsetDateTime ts);

    @Modifying
    @Query("update ShortUrl s set s.accessCount = s.accessCount + 1 where s.shortCode = :code and s.deletedAt is null")
    int incrementAccessCount(String code);
}
