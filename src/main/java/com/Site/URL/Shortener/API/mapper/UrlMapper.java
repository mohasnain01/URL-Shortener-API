package com.Site.URL.Shortener.API.mapper;

import com.Site.URL.Shortener.API.dto.UrlResponseDto;
import com.Site.URL.Shortener.API.entity.ShortUrl;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UrlMapper {

    @Mapping(target = "shortUrl", ignore = true)
    UrlResponseDto toDto(ShortUrl entity);
}