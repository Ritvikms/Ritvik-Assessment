package com.urlshortner.model;

import com.urlshortner.enums.ApprovalAction;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ApprovalLog {
    @Id
    @GeneratedValue
    private Long id;
    private String shortCode;
    private ApprovalAction action;
    private long timestamp;
    private String approver;
    private String reason;
}

