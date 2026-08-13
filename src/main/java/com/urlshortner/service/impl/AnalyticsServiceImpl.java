package com.urlshortner.service.impl;

import com.urlshortner.dto.AnalyticsSummary;
import com.urlshortner.model.ClickLog;
import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.ClickLogRepository;
import com.urlshortner.repository.UrlRepository;
import com.urlshortner.service.AnalyticsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {
    private final UrlRepository urlRepository;
    private final ClickLogRepository clickLogRepository;

    public AnalyticsServiceImpl(UrlRepository urlRepository, ClickLogRepository clickLogRepository) {
        this.urlRepository = urlRepository;
        this.clickLogRepository = clickLogRepository;
    }

    @Override
    public long getClickCount(String shortCode) {
        return urlRepository.findById(shortCode)
                .filter(UrlMapping::isApproved)
                .map(m -> m.getClickCount())
                .orElse(0L);
    }

    @Override
    public List<ClickLog> getClickLogs(String shortCode) {
        return urlRepository.findById(shortCode)
                .filter(UrlMapping::isApproved)
                .map(m -> clickLogRepository.findByShortCode(shortCode))
                .orElse(List.of());
    }

    @Override
    public AnalyticsSummary getSummary(String shortCode) {
        return urlRepository.findById(shortCode)
                .filter(UrlMapping::isApproved)
                .map(m -> {
                    List<ClickLog> logs = clickLogRepository.findByShortCode(shortCode);
                    long count = logs.size();
                    long lastClick = logs.stream().mapToLong(ClickLog::getTimestamp).max().orElse(0);
                    long uniqueIps = logs.stream().map(ClickLog::getClientIp).distinct().count();
                    return new AnalyticsSummary(shortCode, count, lastClick, uniqueIps);
                })
                .orElse(new AnalyticsSummary(shortCode, 0, 0, 0));
    }
}
