package com.urlshortener;

import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.entity.Url;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.service.UrlService;
import com.urlshortener.util.Base62Encoder;
import com.urlshortener.util.IpHasher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock UrlRepository urlRepository;
    @Mock Base62Encoder base62Encoder;
    @Mock IpHasher ipHasher;

    @InjectMocks UrlService urlService;

    @Test
    void shorten_returnsShortCode() {
        ShortenRequest req = new ShortenRequest();
        req.setUrl("https://example.com/very/long/path");

        Url saved = Url.builder().id(1L).shortCode("temp")
                .originalUrl(req.getUrl()).createdAt(Instant.now()).build();

        when(urlRepository.save(any())).thenReturn(saved);
        when(base62Encoder.encode(1L)).thenReturn("abc123");
        when(urlRepository.existsByShortCode("abc123")).thenReturn(false);
        when(ipHasher.hash(anyString())).thenReturn("hashedIp");

        ShortenResponse response = urlService.shorten(req, "Mozilla/5.0", "127.0.0.1");

        assertThat(response.getShortCode()).isEqualTo("abc123");
        assertThat(response.getOriginalUrl()).isEqualTo(req.getUrl());
    }

    @Test
    void resolve_throwsNotFound_whenCodeMissing() {
        when(urlRepository.findByShortCode("xyz")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> urlService.resolveOriginalUrl("xyz"))
                .isInstanceOf(UrlNotFoundException.class)
                .hasMessageContaining("xyz");
    }

    @Test
    void resolve_returnsOriginalUrl_whenFound() {
        Url url = Url.builder().shortCode("abc").originalUrl("https://example.com").build();
        when(urlRepository.findByShortCode("abc")).thenReturn(Optional.of(url));

        String result = urlService.resolveOriginalUrl("abc");
        assertThat(result).isEqualTo("https://example.com");
    }
}
