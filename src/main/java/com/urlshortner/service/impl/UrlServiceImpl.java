package com.urlshortner.service.impl;

import com.urlshortner.appconstants.AppConstants;
import com.urlshortner.enums.ApprovalAction;
import com.urlshortner.exceptions.UrlNotFoundException;
import com.urlshortner.model.ClickLog;
import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.ClickLogRepository;
import com.urlshortner.repository.UrlRepository;
import com.urlshortner.service.UrlService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class UrlServiceImpl implements UrlService {
    private final UrlRepository urlRepository;
    private final ClickLogRepository clickLogRepository;

    public UrlServiceImpl(UrlRepository urlRepository, ClickLogRepository clickLogRepository) {
        this.urlRepository = urlRepository;
        this.clickLogRepository = clickLogRepository;
    }

    @Override
    public String shortenUrl(String originalUrl) {
        log.info("Shortening URL: {}", originalUrl);
        if (StringUtils.isBlank(originalUrl)) {
            throw new IllegalArgumentException(AppConstants.ORIGINAL_URL_CANNOT_BE_EMPTY);
        }
        if (!originalUrl.startsWith(AppConstants.URL_START_WITH_HTTP) && !originalUrl.startsWith(AppConstants.URL_START_WITH_HTTPS)) {
            throw new IllegalArgumentException(AppConstants.URL_START_WITH_ERROR);
        }

        String shortCode = UUID.randomUUID().toString().substring(0, 8);
        boolean autoApprove = originalUrl.startsWith("https://")
                && !originalUrl.contains("blacklist.com");

        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode(shortCode);
        mapping.setOriginalUrl(originalUrl);
        mapping.setCreatedAt(System.currentTimeMillis());
        mapping.setExpiryAt(System.currentTimeMillis() + (24 * 60 * 60 * 1000));
        mapping.setClickCount(0);
        mapping.setApproved(autoApprove);
        mapping.setApprovalStatus(autoApprove ? ApprovalAction.APPROVE.name() : ApprovalAction.PENDING.name());
        urlRepository.save(mapping);
        return shortCode;
    }

    @Override
    public Optional<String> getOriginalUrl(String shortCode, String clientIp) {
        log.info("Resolving short code: {}", shortCode);
        Optional<UrlMapping> mapping = urlRepository.findById(shortCode);
        if (mapping.isEmpty()) {
            throw new UrlNotFoundException(AppConstants.SHORT_CODE_NOT_FOUND);
        }
        UrlMapping urlMapping = mapping.get();

        if (!urlMapping.isApproved()) {
            throw new UrlNotFoundException(AppConstants.SHORT_CODE_NOT_YET_APPROVED);
        }

        if (System.currentTimeMillis() > urlMapping.getExpiryAt()) {
            urlRepository.delete(urlMapping);
            throw new UrlNotFoundException(AppConstants.SHORT_CODE_HAS_EXPIRED);
        }

        urlMapping.setClickCount(urlMapping.getClickCount() + 1);
        urlRepository.save(urlMapping);

        ClickLog clickLog = new ClickLog();
        clickLog.setShortCode(shortCode);
        clickLog.setTimestamp(System.currentTimeMillis());
        clickLog.setClientIp(clientIp);
        clickLogRepository.save(clickLog);

        return Optional.of(urlMapping.getOriginalUrl());
    }

    @Override
    public long getClickCount(String shortCode) {
        return urlRepository.findById(shortCode)
                .map(UrlMapping::getClickCount)
                .orElse(0L);
    }
}
