package com.urlshortner.service;

import com.urlshortner.dto.AnalyticsSummary;
import com.urlshortner.model.ClickLog;
import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.ClickLogRepository;
import com.urlshortner.repository.UrlRepository;
import com.urlshortner.service.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceImplTest {

    private final UrlRepository urlRepository = Mockito.mock(UrlRepository.class);
    private final ClickLogRepository clickLogRepository = Mockito.mock(ClickLogRepository.class);
    private final AnalyticsServiceImpl service = new AnalyticsServiceImpl(urlRepository, clickLogRepository);

    @Test
    void testGetClickCount() {
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abc123");
        mapping.setClickCount(5);
        mapping.setApproved(true);
        mapping.setApprovalStatus("APPROVED");

        Mockito.when(urlRepository.findById("abc123")).thenReturn(Optional.of(mapping));

        long count = service.getClickCount("abc123");
        assertEquals(5, count);
    }

    @Test
    void testGetClickLogs() {
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abc123");
        mapping.setApproved(true);
        mapping.setApprovalStatus("APPROVED");

        Mockito.when(urlRepository.findById("abc123")).thenReturn(Optional.of(mapping));

        ClickLog log1 = new ClickLog();
        log1.setShortCode("abc123");
        log1.setTimestamp(1000L);
        log1.setClientIp("192.168.1.1");

        ClickLog log2 = new ClickLog();
        log2.setShortCode("abc123");
        log2.setTimestamp(2000L);
        log2.setClientIp("192.168.1.2");

        Mockito.when(clickLogRepository.findByShortCode("abc123"))
                .thenReturn(Arrays.asList(log1, log2));

        List<ClickLog> logs = service.getClickLogs("abc123");
        assertEquals(2, logs.size());
    }

    @Test
    void testGetSummary() {
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abc123");
        mapping.setApproved(true);
        mapping.setApprovalStatus("APPROVED");

        Mockito.when(urlRepository.findById("abc123")).thenReturn(Optional.of(mapping));

        ClickLog log1 = new ClickLog();
        log1.setShortCode("abc123");
        log1.setTimestamp(1000L);
        log1.setClientIp("192.168.1.1");

        ClickLog log2 = new ClickLog();
        log2.setShortCode("abc123");
        log2.setTimestamp(2000L);
        log2.setClientIp("192.168.1.1");

        Mockito.when(clickLogRepository.findByShortCode("abc123"))
                .thenReturn(Arrays.asList(log1, log2));

        AnalyticsSummary summary = service.getSummary("abc123");

        assertEquals("abc123", summary.getShortCode());
        assertEquals(2, summary.getTotalClicks());
        assertEquals(2000L, summary.getLastClickTimestamp());
        assertEquals(1, summary.getUniqueIps());
    }
}
