package com.url.shortener.controller;

import com.url.shortener.Exception.ApiException;
import com.url.shortener.dto.ClickEventDto;
import com.url.shortener.dto.UrlMappingDto;
import com.url.shortener.service.UrlMappingService;
import com.url.shortener.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/urls")
public class UrlMappingController {
    private final UrlMappingService mappingService;
    private final UserService userService;

    public UrlMappingController(UrlMappingService mappingService, UserService userService) {
        this.mappingService = mappingService;
        this.userService = userService;
    }

    @PostMapping("/shorten")
    public UrlMappingDto createShortUrl(@RequestBody Map<String, String> request, Principal principal) {
        String url = request.getOrDefault("originalUrl", request.get("OriginalUrl"));
        return mappingService.createShortUrl(url, userService.getUser(principal.getName()));
    }

    @GetMapping("/myUrls")
    public List<UrlMappingDto> getUrls(Principal principal) {
        return mappingService.getMyUrls(userService.getUser(principal.getName()));
    }

    @GetMapping("/analytics/{shortUrl}")
    public List<ClickEventDto> getUrlAnalytics(@PathVariable String shortUrl, Principal principal,
            @RequestParam LocalDateTime startDate, @RequestParam LocalDateTime endDate) {
        validateRange(startDate, endDate);
        return mappingService.getClickEventsByDate(userService.getUser(principal.getName()), shortUrl,
                startDate, endDate);
    }

    @GetMapping("/analytics/totalClicks")
    public Map<LocalDate, Long> getTotalClicksByDate(Principal principal,
            @RequestParam LocalDateTime startDate, @RequestParam LocalDateTime endDate) {
        validateRange(startDate, endDate);
        return mappingService.getTotalClicksByUserAndDate(userService.getUser(principal.getName()),
                startDate, endDate);
    }

    private void validateRange(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Start date must come before the end date.");
        }
    }
}
