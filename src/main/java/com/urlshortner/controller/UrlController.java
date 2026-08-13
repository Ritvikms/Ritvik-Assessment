package com.urlshortner.controller;

import com.urlshortner.appconstants.AppConstants;
import com.urlshortner.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping(("/api/url"))
@Tag(name = "URL Shortener", description = "Operations for shortening and resolving URLs")
public class UrlController {
    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/shorten")
    @Operation(summary = "Shorten a URL", description = "Generates a short code for the given original URL")
    public String shorten(@RequestParam String url) {
        return service.shortenUrl(url);
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Resolve a short code", description = "Returns the original URL for a given short code")
    public String resolve(@PathVariable String shortCode, HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        Optional<String> originalUrl = service.getOriginalUrl(shortCode, clientIp);
        return originalUrl.orElse(AppConstants.URL_NOT_FOUND_OR_EXPIRED);
    }

}
