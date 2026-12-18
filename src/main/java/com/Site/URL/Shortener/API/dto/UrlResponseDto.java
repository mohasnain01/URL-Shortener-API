package com.Site.URL.Shortener.API.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
public class UrlResponseDto {

    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private LocalDateTime createAt;
    private Long clickCount;
}
