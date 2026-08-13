package com.urlshortner.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class UrlMapping {
    @Id
    private String shortCode;
    private String originalUrl;
    private long createdAt;
    private long expiryAt;
    private long clickCount;
    private boolean approved;
    private String approvalStatus;
}
