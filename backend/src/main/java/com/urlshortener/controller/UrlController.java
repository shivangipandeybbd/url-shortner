package com.urlshortener.controller;

import com.urlshortener.dto.ApiResponse;
import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.service.RateLimiterService;
import com.urlshortener.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "URL Shortener", description = "Shorten and resolve URLs")
public class UrlController {

    private final UrlService urlService;
    private final RateLimiterService rateLimiterService;

    @PostMapping("/api/v1/urls")
    @Operation(summary = "Shorten a URL", description = "Accepts a long URL, returns a short code")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "URL shortened successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid URL"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Rate limit exceeded"),
    })
    public ResponseEntity<ApiResponse<ShortenResponse>> shorten(
            @Valid @RequestBody ShortenRequest request,
            HttpServletRequest httpRequest) {

        String ip = getClientIp(httpRequest);
        rateLimiterService.checkLimit(ip);

        ShortenResponse response = urlService.shorten(
                request,
                httpRequest.getHeader("User-Agent"),
                ip
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Redirect to original URL")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "302", description = "Redirect to original URL"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Short code not found"),
    })
    public ResponseEntity<Void> redirect(
            @PathVariable String code,
            HttpServletRequest httpRequest) {

        // Resolve URL (throws UrlNotFoundException if not found)
        String originalUrl = urlService.resolveOriginalUrl(code);

        // TODO Week 2: publish ClickEvent to Kafka asynchronously here

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, originalUrl)
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
