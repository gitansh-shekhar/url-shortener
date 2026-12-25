package com.url.shortener.repository;

import com.url.shortener.models.UrlMapping;
import com.url.shortener.models.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UrlMapping> findByShortUrl(String shortUrl);
    Optional<UrlMapping> findByShortUrlAndUser(String shortUrl, User user);
    boolean existsByShortUrl(String shortUrl);
    List<UrlMapping> findByUserOrderByCreatedAtDesc(User user);
}
