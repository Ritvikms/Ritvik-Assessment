package com.urlshortner.service;

import java.util.Optional;

public interface UrlService {
    String shortenUrl(String originalUrl);
    Optional<String> getOriginalUrl(String shortCode, String clientIp);
    long getClickCount(String shortCode);
}