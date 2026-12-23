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
    private String OriginalUrl;
    private String ShortUrl;
    private Long clickCount;
    private LocalDateTime createdDate;
    private String Username;
}
