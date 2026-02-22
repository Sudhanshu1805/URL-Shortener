package com.sudhanshu.urlshortener.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "short_urls",
        indexes = {
            @Index(name = "ix_short_code_active", columnList = "short_code")
        },
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_short_code", columnNames = {"short_code"})
        }
)
public class ShortUrl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "short_code", nullable = false, length = 10, unique = true)
    private String shortCode;

    @Column(name = "original_url", nullable = false, columnDefinition = "text")
    private String originalUrl;

    @Column(name = "normalized_url", nullable = false, columnDefinition = "text")
    private String normalizedUrl;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "access_count", nullable = false)
    private long accessCount;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "deleted_at", nullable = false)
    private OffsetDateTime deletedAt;

    protected ShortUrl(){} //JPA

    public ShortUrl(String shortCode, String originalUrl, String normalizedUrl, OffsetDateTime now){
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.normalizedUrl = normalizedUrl;
        this.createdAt = now;
        this.updatedAt = now;
        this.accessCount = 0L;
    }

    //Getters
    public Long getId(){
        return id;
    }

    public String getShortCode(){
        return shortCode;
    }

    public String getOriginalUrl(){
        return originalUrl;
    }

    public String getNormalizedUrl(){
        return normalizedUrl;
    }

    public long getAccessCount(){
        return accessCount;
    }

    public OffsetDateTime getCreatedAt(){
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt(){
        return updatedAt;
    }

    public OffsetDateTime getDeletedAt(){
        return deletedAt;
    }

    //Setters
    public void setOriginalUrl(String originalUrl){this.originalUrl = originalUrl;}
    public void setNormalizedUrl(String normalizedUrl){this.normalizedUrl = normalizedUrl;}
    public void setUpdatedAt(OffsetDateTime updatedAt){this.updatedAt = updatedAt;}
    public void setDeletedAt(OffsetDateTime updatedAt){this.updatedAt = updatedAt;}
    public void incrementAccessCount(){this.accessCount++;}
}
