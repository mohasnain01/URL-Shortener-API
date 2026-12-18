
package com.Site.URL.Shortener.API.service;

import com.Site.URL.Shortener.API.dto.UrlRequestDto;
import com.Site.URL.Shortener.API.dto.UrlResponseDto;
import com.Site.URL.Shortener.API.entity.ShortUrl;
import com.Site.URL.Shortener.API.exception.UrlNotFoundException;
import com.Site.URL.Shortener.API.mapper.UrlMapper;
import com.Site.URL.Shortener.API.repository.UrlRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UrlServiceImpl implements UrlService {

    private final UrlRepository urlRepository;
    private final UrlMapper urlMapper;

    @Value("${app.base-url:http://localhost:8989}")
    private String baseUrl;

    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final SecureRandom RANDOM = new SecureRandom();

    // Create Short URL
    @Override
    public UrlResponseDto createShortUrl(UrlRequestDto request) {

        String originalUrl = request.getOriginalUrl().trim();

        validateUrl(originalUrl);

        ShortUrl entity = new ShortUrl();
        entity.setOriginalUrl(originalUrl);
        entity.setShortCode(generateUniqueCode());

        ShortUrl saved = urlRepository.save(entity);

        return toResponse(saved);
    }

    // Get All URLs
    @Override
    @Transactional(readOnly = true)
    public List<UrlResponseDto> getAllUrls() {

        return urlRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get URL By Code
    @Override
    @Transactional(readOnly = true)
    public UrlResponseDto getUrlByCode(String code) {

        return toResponse(findByCode(code));
    }

    // Redirect to Original URL
    @Override
    @Transactional
    public String getOriginalUrl(String code) {

        ShortUrl entity = findByCode(code);

        entity.setClickCount(entity.getClickCount() + 1);

        return entity.getOriginalUrl();
    }

    // Delete URL
    @Override
    public void deleteByCode(String code) {

        urlRepository.delete(findByCode(code));
    }

    // Find URL By Short Code
    private ShortUrl findByCode(String code) {

        return urlRepository.findByShortCode(code)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "Short URL not found: " + code
                        )
                );
    }

    // Entity to DTO
    private UrlResponseDto toResponse(ShortUrl entity) {

        UrlResponseDto dto = urlMapper.toDto(entity);

        String url = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;

        dto.setShortUrl(url + "/" + entity.getShortCode());

        return dto;
    }

    // Generate Unique Short Code
    private String generateUniqueCode() {

        for (int attempt = 0; attempt < 10; attempt++) {

            StringBuilder code = new StringBuilder();

            for (int i = 0; i < 6; i++) {
                code.append(
                        CHARACTERS.charAt(
                                RANDOM.nextInt(CHARACTERS.length())
                        )
                );
            }

            String candidate = code.toString();

            if (!urlRepository.existsByShortCode(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException(
                "Could not generate a unique short code. Please retry."
        );
    }

    // Validate Original URL
    private void validateUrl(String value) {

        URI uri;

        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Enter a valid HTTP or HTTPS URL", ex
            );
        }

        boolean validScheme =
                "http".equalsIgnoreCase(uri.getScheme())
                        || "https".equalsIgnoreCase(uri.getScheme());

        if (!uri.isAbsolute()
                || !validScheme
                || uri.getHost() == null
                || uri.getUserInfo() != null) {

            throw new IllegalArgumentException(
                    "Enter a valid HTTP or HTTPS URL"
            );
        }
    }
}
