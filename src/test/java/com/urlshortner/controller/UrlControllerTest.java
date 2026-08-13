package com.urlshortner.controller;

import com.urlshortner.UrlshortnerApplication;
import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.UrlRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest(classes = UrlshortnerApplication.class)
@AutoConfigureMockMvc
class UrlControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UrlRepository urlRepository;

    @Test
    void testShortenAndResolveApproved() throws Exception {
        String shortCode = mockMvc.perform(post("/api/url/shorten")
                            .param("url", "http://example.com")
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

        UrlMapping mapping = urlRepository.findById(shortCode).orElseThrow();
        mapping.setApproved(true);
        mapping.setApprovalStatus("APPROVED");
        mapping.setExpiryAt(System.currentTimeMillis() + 100000);
        urlRepository.save(mapping);

        mockMvc.perform(get("/api/url/" + shortCode))
                .andExpect(status().isOk())
                .andExpect(content().string("http://example.com"));
    }

    @Test
    void testResolveUnapprovedUrl() throws Exception {
        String shortCode = mockMvc.perform(post("/api/url/shorten")
                            .param("url", "http://example.com")
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

        mockMvc.perform(get("/api/url/" + shortCode))
                .andExpect(status().isForbidden());
    }
}