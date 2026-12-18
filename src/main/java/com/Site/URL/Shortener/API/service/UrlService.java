package com.Site.URL.Shortener.API.service;

import com.Site.URL.Shortener.API.dto.UrlRequestDto;
import com.Site.URL.Shortener.API.dto.UrlResponseDto;

import java.util.List;

public interface UrlService {
    UrlResponseDto createShortUrl(UrlRequestDto request);
    List<UrlResponseDto> getAllUrls();
    UrlResponseDto getUrlByCode(String code);
    String getOriginalUrl(String code);
    void deleteByCode(String code);

}
