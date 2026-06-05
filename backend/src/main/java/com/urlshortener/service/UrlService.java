package com.urlshortener.service;

import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.entity.Url;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.util.Base62Encoder;
import com.urlshortener.util.IpHasher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UrlService {

    private final UrlRepository urlRepository;
    private final Base62Encoder base62Encoder;
    private final IpHasher ipHasher;

    @Value("${app.base-url}")
    private String baseUrl;

    @Transactional
    public ShortenResponse shorten(ShortenRequest request, String userAgent, String ip) {
        Url saved = urlRepository.save(
            Url.builder()
                .shortCode("temp")      // placeholder — real code set below
                .originalUrl(request.getUrl())
                .userAgent(userAgent)
                .ipHash(ipHasher.hash(ip))
                .build()
        );

        // Generate Base62 code from the auto-incremented DB id
        String shortCode = generateUniqueCode(saved.getId());
        saved.setShortCode(shortCode);
        urlRepository.save(saved);

        log.info("Shortened {} → {}", request.getUrl(), shortCode);

        return ShortenResponse.builder()
                .shortCode(shortCode)
                .shortUrl(baseUrl + "/" + shortCode)
                .originalUrl(request.getUrl())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public String resolveOriginalUrl(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
                .map(Url::getOriginalUrl)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));
    }

    /**
     * Encodes the ID using Base62.
     * On the rare collision (ID already used), bumps by 1 and retries.
     */
    private String generateUniqueCode(long id) {
        String code = base62Encoder.encode(id);
        int attempts = 0;
        while (urlRepository.existsByShortCode(code) && attempts < 5) {
            code = base62Encoder.encode(id + (long) Math.pow(10, attempts));
            attempts++;
        }
        return code;
    }
}
