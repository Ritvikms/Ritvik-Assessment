package com.urlshortner.controller;

import com.urlshortner.dto.AnalyticsSummary;
import com.urlshortner.model.AnalyticsAccessLog;
import com.urlshortner.model.ClickLog;
import com.urlshortner.repository.AnalyticsAccessLogRepository;
import com.urlshortner.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/analytics")
@Tag(name = "Analytics", description = "Endpoints for click tracking and analytics")
//@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final AnalyticsAccessLogRepository analyticsAccessLogRepository;
    public AnalyticsController(AnalyticsService analyticsService, AnalyticsAccessLogRepository analyticsAccessLogRepository) {
        this.analyticsService = analyticsService;
        this.analyticsAccessLogRepository = analyticsAccessLogRepository;
    }

    @GetMapping("/{shortCode}/count")
    @Operation(summary = "Get click count", description = "Returns the total number of clicks for a given short code")
    public long getClickCount(@PathVariable String shortCode) {
        analyticsLogging(shortCode, "getClickCount");
        return analyticsService.getClickCount(shortCode);
    }

    @GetMapping("/{shortCode}/logs")
    @Operation(summary = "Get click logs", description = "Returns detailed click logs (timestamp, client IP) for a given short code")
    public List<ClickLog> getClickLogs(@PathVariable String shortCode) {
        analyticsLogging(shortCode, "getClickLogs");
        return analyticsService.getClickLogs(shortCode);
    }

    @GetMapping("/{shortCode}/summary")
    @Operation(summary = "Get analytics summary", description = "Returns a summary including total clicks, last click timestamp, and unique IPs")
    public AnalyticsSummary getSummary(@PathVariable String shortCode) {
        analyticsLogging(shortCode, "getSummary");
        return analyticsService.getSummary(shortCode);
    }

    private void analyticsLogging(String shortCode, String operation) {
        AnalyticsAccessLog log = new AnalyticsAccessLog();
        log.setShortCode(shortCode);
        log.setTimestamp(System.currentTimeMillis());
        log.setAccessedBy("admin");
        log.setOperation(operation);
        analyticsAccessLogRepository.save(log);
    }

}
