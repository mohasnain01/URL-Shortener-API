package com.Site.URL.Shortener.API.controller;

import com.Site.URL.Shortener.API.dto.UrlRequestDto;
import com.Site.URL.Shortener.API.dto.UrlResponseDto;
import com.Site.URL.Shortener.API.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    // Create Short URL
    @PostMapping("/api")
    public ResponseEntity<UrlResponseDto> createShortUrl(
            @Valid @RequestBody UrlRequestDto request) {

        UrlResponseDto response = urlService.createShortUrl(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get All URLs
    @GetMapping("/urls")
    public ResponseEntity<List<UrlResponseDto>> getAllUrls() {
        return ResponseEntity.ok(urlService.getAllUrls());
    }

    // Get URL By Code
    @GetMapping("/urls/{code}")
    public ResponseEntity<UrlResponseDto> getUrlByIdCode(
            @PathVariable String code) {

        return ResponseEntity.ok(urlService.getUrlByCode(code));
    }

    // Delete URL
    @DeleteMapping("/delete/{code}")
    public ResponseEntity<Void> deleteUrl(@PathVariable String code) {
        urlService.deleteByCode(code);
        return ResponseEntity.noContent().build();
    }

    // Redirect Short URL to Original URL
    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {

        String originalUrl = urlService.getOriginalUrl(code);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }
}