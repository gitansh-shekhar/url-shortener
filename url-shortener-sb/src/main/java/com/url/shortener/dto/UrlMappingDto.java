package com.url.shortener.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UrlMappingDto {

    private Long id;
    private String originalUrl;
    private String shortUrl;
    private Long clickCount;
    private LocalDateTime createdDate;
    private String username;
}
