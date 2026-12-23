package com.url.shortener.controller;
import com.url.shortener.dto.ClickEventDto;
import com.url.shortener.dto.UrlMappingDto;
import com.url.shortener.models.ClickEvent;
import com.url.shortener.models.User;
import com.url.shortener.service.UrlMappingService;
import com.url.shortener.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/urls")
public class UrlMappingController {

    private UrlMappingService mappingService;
    private UserService userService;
    public UrlMappingController(UrlMappingService service , UserService userService){
        this.mappingService = service;
        this.userService = userService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<UrlMappingDto> createShortUrl(@RequestBody Map<String, String > request , Principal principal){
           String originalUrl = request.get("OriginalUrl");

           User user = userService.getUser(principal.getName());
           UrlMappingDto  urlMappingDto= mappingService.createShortUrl(originalUrl, user);
           return ResponseEntity.ok(urlMappingDto);
    }

    @GetMapping("/myUrls")
    public ResponseEntity<List<UrlMappingDto>> getUrls(Principal principal){
        return ResponseEntity.ok(mappingService.getMyUrls(userService.getUser(principal.getName())));
    }


    @GetMapping("/analytics/{shortUrl}")
    public ResponseEntity<List<ClickEventDto>> getUrlAnalytics(@PathVariable String shortUrl , @RequestParam("startDate")String
                                                         startDate , @RequestParam("endDate") String endDate){

        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime start = LocalDateTime.parse(startDate , formatter);
        LocalDateTime end = LocalDateTime.parse(endDate , formatter);
        return ResponseEntity.ok(mappingService.getClickEventsByDate(shortUrl , start , end));
    }
    @GetMapping("/analytics/totalClicks")
    public ResponseEntity<Map<LocalDate,Long>> getTotalClicksByDate(Principal principal ,@RequestParam("startDate")String
            startDate , @RequestParam("endDate") String endDate){
        User user = userService.getUser(principal.getName());
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime start = LocalDateTime.parse(startDate , formatter);
        LocalDateTime end = LocalDateTime.parse(endDate , formatter);
        return ResponseEntity.ok(mappingService.getTotalClicksByUserAndDate(user , start , end));
    }


}
