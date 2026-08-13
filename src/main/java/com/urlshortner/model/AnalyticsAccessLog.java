package com.urlshortner.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AnalyticsAccessLog {
    @Id
    @GeneratedValue
    private Long id;
    private String shortCode;
    private long timestamp;
    private String accessedBy;
    private String operation;
}