package com.urlshortner.dto;

import lombok.Data;

@Data
public class AnalyticsSummary {
    private final String shortCode;
    private final long totalClicks;
    private final long lastClickTimestamp;
    private final long uniqueIps;
}
