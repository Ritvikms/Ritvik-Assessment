package com.urlshortner.controller;

import com.urlshortner.enums.ApprovalAction;
import com.urlshortner.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/approval")
@Tag(name = "Approval", description = "Endpoints for approving or rejecting shortened URLs")
//@SecurityRequirement(name = "bearerAuth")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PostMapping("/{shortCode}")
    @Operation(summary = "Process approval", description = "Approve or reject a short code using a single endpoint")
    public String processApproval(
            @PathVariable String shortCode,
            @RequestParam ApprovalAction action,
            @RequestParam String approver,
            @RequestParam(required = false) String reason) {

        approvalService.processApproval(shortCode, action, approver, reason);
        return "Short code " + shortCode + " has been " + action.name().toLowerCase();
    }
}
