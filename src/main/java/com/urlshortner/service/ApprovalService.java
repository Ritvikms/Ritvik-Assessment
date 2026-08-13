package com.urlshortner.service;

import com.urlshortner.enums.ApprovalAction;

public interface ApprovalService {
    void processApproval(String shortCode, ApprovalAction action, String approver, String reason);
}

