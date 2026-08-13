package com.urlshortner.scheduler;

import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.UrlRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CleanupScheduler {
    private final UrlRepository repository;

    public CleanupScheduler(UrlRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void cleanupExpiredUrls() {
        List<UrlMapping> allMappings = repository.findAll();
        long now = System.currentTimeMillis();
        allMappings.stream()
                .filter(m -> now > m.getExpiryAt())
                .forEach(repository::delete);
    }
}
