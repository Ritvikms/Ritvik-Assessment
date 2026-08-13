package com.urlshortner.service;

import com.urlshortner.dto.AnalyticsSummary;
import com.urlshortner.model.ClickLog;

import java.util.List;

public interface AnalyticsService {
    long getClickCount(String shortCode);
    List<ClickLog> getClickLogs(String shortCode);
    AnalyticsSummary getSummary(String shortCode);
}
