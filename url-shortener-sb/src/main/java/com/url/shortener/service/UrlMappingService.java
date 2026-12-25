package com.url.shortener.service;

import com.url.shortener.Exception.ApiException;
import com.url.shortener.dto.ClickEventDto;
import com.url.shortener.dto.UrlMappingDto;
import com.url.shortener.models.ClickEvent;
import com.url.shortener.models.UrlMapping;
import com.url.shortener.models.User;
import com.url.shortener.repository.ClickEventRepository;
import com.url.shortener.repository.UrlMappingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class UrlMappingService {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmnopqrstuvwxyz";
    private final SecureRandom random = new SecureRandom();
    private final UrlMappingRepository links;
    private final ClickEventRepository clicks;

    public UrlMappingService(UrlMappingRepository links, ClickEventRepository clicks) {
        this.links = links;
        this.clicks = clicks;
    }

    public UrlMappingDto createShortUrl(String originalUrl, User user) {
        UrlMapping link = new UrlMapping();
        link.setOriginalUrl(validateDestination(originalUrl));
        link.setShortUrl(generateShortUrl());
        link.setCreatedAt(LocalDateTime.now());
        link.setUser(user);
        return convert(links.save(link));
    }

    private String validateDestination(String input) {
        try {
            URI uri = new URI(input == null ? "" : input.trim());
            if (("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null && uri.getUserInfo() == null && uri.getPort() <= 65535
                    && uri.toASCIIString().length() <= 4096) {
                return uri.toASCIIString();
            }
        } catch (URISyntaxException ignored) {
            // Invalid destinations share the same validation response.
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Enter an HTTP or HTTPS URL up to 4096 characters.");
    }

    private UrlMappingDto convert(UrlMapping link) {
        return new UrlMappingDto(link.getId(), link.getOriginalUrl(), link.getShortUrl(),
                link.getClickCount(), link.getCreatedAt(), link.getUser().getUsername());
    }

    private String generateShortUrl() {
        String code;
        do {
            StringBuilder candidate = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                candidate.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
            }
            code = candidate.toString();
        } while (links.existsByShortUrl(code));
        return code;
    }

    public List<UrlMappingDto> getMyUrls(User user) {
        return links.findByUserOrderByCreatedAtDesc(user).stream().map(this::convert).toList();
    }

    public List<ClickEventDto> getClickEventsByDate(User user, String code, LocalDateTime start, LocalDateTime end) {
        UrlMapping link = links.findByShortUrlAndUser(code, user).orElseThrow(this::missingLink);
        return clicks.dailyClicks(user, link, start, end).stream()
                .map(row -> new ClickEventDto(row.getClickDate(), row.getTotal())).toList();
    }

    public Map<LocalDate, Long> getTotalClicksByUserAndDate(User user, LocalDateTime start, LocalDateTime end) {
        Map<LocalDate, Long> totals = new TreeMap<>();
        clicks.dailyClicks(user, null, start, end).forEach(row -> totals.put(row.getClickDate(), row.getTotal()));
        return totals;
    }

    @Transactional
    public String recordClick(String code) {
        UrlMapping link = links.findByShortUrl(code).orElseThrow(this::missingLink);
        link.setClickCount(link.getClickCount() + 1);
        ClickEvent event = new ClickEvent();
        event.setClickedAt(LocalDateTime.now());
        event.setUrlMapping(link);
        clicks.save(event);
        return link.getOriginalUrl();
    }

    private ApiException missingLink() {
        return new ApiException(HttpStatus.NOT_FOUND, "Short link not found.");
    }
}
