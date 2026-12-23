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
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class UrlMappingService {
    private UrlMappingRepository urlMappingRepository;
    private ClickEventRepository clickEventRepository;
    public UrlMappingService (UrlMappingRepository urlMappingRepository,
                              ClickEventRepository clickEventRepository){
        this.urlMappingRepository = urlMappingRepository;
        this.clickEventRepository = clickEventRepository;
    }
    public UrlMappingDto createShortUrl(String originalUrl, User user) {

          String shortUrl = generateShortUrl(originalUrl);
          UrlMapping urlMapping  = new UrlMapping();
          urlMapping.setOriginalUrl(originalUrl);
          urlMapping.setShortUrl(shortUrl);
          urlMapping.setCreatedAt(LocalDateTime.now());
          urlMapping.setUser(user);
          UrlMapping savedUrlMapping = urlMappingRepository.save(urlMapping);
          return convert(savedUrlMapping);
    }
    private UrlMappingDto convert(UrlMapping urlMapping){
        UrlMappingDto urlMappingDto = new UrlMappingDto();

        urlMappingDto.setOriginalUrl(urlMapping.getOriginalUrl());
        urlMappingDto.setShortUrl(urlMapping.getShortUrl());
        urlMappingDto.setId(urlMapping.getId());
        urlMappingDto.setUsername(urlMapping.getUser().getUsername());
        urlMappingDto.setCreatedDate(urlMapping.getCreatedAt());
        urlMappingDto.setClickCount(urlMapping.getClickCount());
        return urlMappingDto;
    }
    private String generateShortUrl(String originalUrl){
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ12334567890abcdefghijklmnopqrstuvwxyz";

        Random random = new Random();

        StringBuilder shortUrl = new StringBuilder(8);

        for(int i=0 ; i<8 ; i++){
            shortUrl.append(characters.charAt(random.nextInt(characters.length())));
        }
        return shortUrl.toString();
    }

    public List<UrlMappingDto> getMyUrls(User user) {
         Optional<List<UrlMapping>>  optional = urlMappingRepository.findByUser(user);
         List<UrlMapping> list = optional.get();
         return list.stream().map(urlMapping -> convert(urlMapping)).toList();
    }

    public List<ClickEventDto> getClickEventsByDate(String shortUrl, LocalDateTime start, LocalDateTime end) {
         Optional<UrlMapping> urlMapping = urlMappingRepository.findByShortUrl(shortUrl);
         if(urlMapping !=null){

             List<ClickEvent> events= clickEventRepository.findByUrlMappingAndClickedAtBetween(urlMapping.get() , start , end);
             HashMap<LocalDate , Long> map  = new HashMap<>();
             for(ClickEvent event : events){
                 LocalDate  localDate= LocalDate.from(event.getClickedAt());
                 map.put(localDate , map.getOrDefault(localDate, 0L)+1);
             }
             List<ClickEventDto> evetsDto = new ArrayList<>();
             for(LocalDate key : map.keySet()){
                 ClickEventDto temp = new ClickEventDto();
                 temp.setClickDate(key);
                 temp.setCount(map.get(key));
             }
             return evetsDto;
         }
         return null;
    }

    public Map<LocalDate, Long> getTotalClicksByUserAndDate(User user, LocalDateTime start, LocalDateTime end) {
        Optional<List<UrlMapping>> urlMappings = urlMappingRepository.findByUser(user);
        if(urlMappings !=null){
            List<ClickEvent> events = clickEventRepository.findByUrlMappingInAndClickedAtBetween(urlMappings.get() , start , end);
            HashMap<LocalDate , Long> clickEventCounts = new HashMap<>();
            for(ClickEvent event : events){
                LocalDate  localDate= LocalDate.from(event.getClickedAt());
                clickEventCounts.put(localDate , clickEventCounts.getOrDefault(localDate, 0L)+1);
            }
            return clickEventCounts;
        }
        return null;
    }

    public UrlMapping findByShortUrl(String shortUrl) {

        Optional<UrlMapping> urlMapping = urlMappingRepository.findByShortUrl(shortUrl);
        if(urlMapping.isPresent()){
             UrlMapping urlMapping1 = urlMapping.get();
             urlMapping1.setClickCount(urlMapping1.getClickCount()+1);
             ClickEvent clickEvent = new ClickEvent();
             clickEvent.setClickedAt(LocalDateTime.now());
             clickEvent.setUrlMapping(urlMapping1);
             urlMappingRepository.save(urlMapping1);
             clickEventRepository.save(clickEvent);
            return urlMapping1;
        }
        else throw new ApiException(HttpStatus.NOT_FOUND , "Invalid Url");
    }
}
