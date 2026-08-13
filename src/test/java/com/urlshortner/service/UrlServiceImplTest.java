package com.urlshortner.service;

import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.ClickLogRepository;
import com.urlshortner.repository.UrlRepository;
import com.urlshortner.service.impl.UrlServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UrlServiceImplTest {

    private final UrlRepository repository = Mockito.mock(UrlRepository.class);
    private final ClickLogRepository clickLogRepository = Mockito.mock(ClickLogRepository.class);
    private final UrlServiceImpl service = new UrlServiceImpl(repository, clickLogRepository);

    @Test
    void testShortenUrl() {
        String shortCode = service.shortenUrl("http://example.com");
        assertNotNull(shortCode);
        assertEquals(8, shortCode.length());
    }

    @Test
    void testGetOriginalUrl() {
        UrlMapping mapping = new UrlMapping();
        mapping.setShortCode("abcd1234");
        mapping.setOriginalUrl("http://example.com");
        mapping.setClickCount(0);
        mapping.setApproved(true);
        mapping.setApprovalStatus("APPROVED");
        mapping.setCreatedAt(System.currentTimeMillis());
        mapping.setExpiryAt(System.currentTimeMillis() + 100000); // ensure not expired

        Mockito.when(repository.findById("abcd1234")).thenReturn(Optional.of(mapping));

        Optional<String> result = service.getOriginalUrl("abcd1234", "127.0.0.1");
        assertTrue(result.isPresent());
        assertEquals("http://example.com", result.get());
    }
}
