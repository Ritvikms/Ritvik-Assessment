package com.urlshortner.service.impl;

import com.urlshortner.enums.ApprovalAction;
import com.urlshortner.exceptions.UrlNotFoundException;
import com.urlshortner.model.ApprovalLog;
import com.urlshortner.model.UrlMapping;
import com.urlshortner.repository.ApprovalLogRepository;
import com.urlshortner.repository.UrlRepository;
import com.urlshortner.service.ApprovalService;
import org.springframework.stereotype.Service;

@Service
public class ApprovalServiceImpl implements ApprovalService {

    private final UrlRepository urlRepository;
    private final ApprovalLogRepository approvalLogRepository;

    public ApprovalServiceImpl(UrlRepository urlRepository, ApprovalLogRepository approvalLogRepository) {
        this.urlRepository = urlRepository;
        this.approvalLogRepository = approvalLogRepository;
    }

    @Override
    public void processApproval(String shortCode, ApprovalAction action, String approver, String reason) {
        UrlMapping mapping = urlRepository.findById(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short code not found"));

        if (action == ApprovalAction.APPROVE) {
            mapping.setApproved(true);
            mapping.setApprovalStatus("APPROVED");
        } else {
            mapping.setApproved(false);
            mapping.setApprovalStatus("REJECTED");
        }
        urlRepository.save(mapping);

        ApprovalLog log = new ApprovalLog();
        log.setShortCode(shortCode);
        log.setAction(action);
        log.setTimestamp(System.currentTimeMillis());
        log.setApprover(approver);
        log.setReason(reason);
        approvalLogRepository.save(log);
    }
}
