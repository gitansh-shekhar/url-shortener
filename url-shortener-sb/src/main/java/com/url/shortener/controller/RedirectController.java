package com.url.shortener.controller;

import com.url.shortener.models.UrlMapping;
import com.url.shortener.service.UrlMappingService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {
    private UrlMappingService urlMappingService;

    public RedirectController(UrlMappingService urlMappingService){
        this.urlMappingService = urlMappingService;
    }
    @GetMapping("/{shortUrl}")
    public ResponseEntity<Void> redirect(@PathVariable String shortUrl){

        UrlMapping urlMapping = urlMappingService.findByShortUrl(shortUrl);

        if(shortUrl !=null){
            HttpHeaders headers = new HttpHeaders();
            headers.add("Location" , urlMapping.getOriginalUrl());
            return ResponseEntity.status(302).headers(headers).build();
        }
        else return ResponseEntity.notFound().build();
    }
}
