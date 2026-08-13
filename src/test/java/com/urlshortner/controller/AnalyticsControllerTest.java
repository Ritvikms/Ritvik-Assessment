package com.urlshortner.controller;

import com.urlshortner.UrlshortnerApplication;
import com.urlshortner.model.ClickLog;
import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.ClickLogRepository;
import com.urlshortner.repository.UrlRepository;
import com.urlshortner.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = UrlshortnerApplication.class)
@AutoConfigureMockMvc
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UrlRepository urlRepository;

    @Autowired
    private ClickLogRepository clickLogRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private String token;

    @BeforeEach
    void setup() {
        urlRepository.deleteAll();
        clickLogRepository.deleteAll();

        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abc123");
        mapping.setOriginalUrl("http://example.com");
        mapping.setClickCount(2);
        mapping.setCreatedAt(System.currentTimeMillis());
        mapping.setExpiryAt(System.currentTimeMillis() + 100000);
        mapping.setApproved(true);
        mapping.setApprovalStatus("APPROVED");
        urlRepository.save(mapping);

        ClickLog log1 = new ClickLog();
        log1.setShortCode("abc123");
        log1.setTimestamp(System.currentTimeMillis());
        log1.setClientIp("192.168.1.1");

        ClickLog log2 = new ClickLog();
        log2.setShortCode("abc123");
        log2.setTimestamp(System.currentTimeMillis());
        log2.setClientIp("192.168.1.2");

        clickLogRepository.saveAll(List.of(log1, log2));

        // Generate token using the same JwtUtil bean
        token = jwtUtil.generateToken("admin", "ROLE_ADMIN");
    }

    @Test
    void testGetClickCount() throws Exception {
        mockMvc.perform(get("/api/analytics/abc123/count")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));
    }

    @Test
    void testGetClickLogs() throws Exception {
        mockMvc.perform(get("/api/analytics/abc123/logs")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clientIp").exists());
    }

    @Test
    void testGetSummary() throws Exception {
        mockMvc.perform(get("/api/analytics/abc123/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("abc123"))
                .andExpect(jsonPath("$.totalClicks").value(2))
                .andExpect(jsonPath("$.uniqueIps").value(2));
    }
}
