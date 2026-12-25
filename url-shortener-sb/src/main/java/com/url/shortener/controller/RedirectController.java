package com.url.shortener.controller;

import com.url.shortener.service.UrlMappingService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class RedirectController {
    private final UrlMappingService service;

    public RedirectController(UrlMappingService service) {
        this.service = service;
    }

    @GetMapping({"/{shortUrl}", "/s/{shortUrl}"})
    public ResponseEntity<Void> redirect(@PathVariable String shortUrl) {
        return ResponseEntity.status(302).cacheControl(CacheControl.noStore())
                .location(URI.create(service.recordClick(shortUrl))).build();
    }
}
