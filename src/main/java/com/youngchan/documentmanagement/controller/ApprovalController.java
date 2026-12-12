package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.dto.ApprovalCreateRequest;
import com.youngchan.documentmanagement.dto.ApprovalDecisionRequest;
import com.youngchan.documentmanagement.dto.ApprovalResponse;
import com.youngchan.documentmanagement.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    // 메서드 구현
    @PostMapping
    public ResponseEntity<ApprovalResponse> createApproval(@Valid @RequestBody ApprovalCreateRequest  request, Principal principal)
    {
        ApprovalResponse response = approvalService.createApproval(request.getDocumentId(), request.getApproverId(), principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{approvalId}")
    public ResponseEntity<ApprovalResponse> getApproval(@PathVariable Long approvalId, Principal principal)
    {
        ApprovalResponse response = approvalService.getApproval(approvalId, principal.getName());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/documents/{documentId}")
    public ResponseEntity<List<ApprovalResponse>> getDocumentApprovals(@PathVariable Long documentId, Principal principal)
    {
        List<ApprovalResponse> responseList = approvalService.getDocumentApprovals(documentId, principal.getName());
        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ApprovalResponse>> getPendingApprovals(Principal principal)
    {
        List<ApprovalResponse> responseList = approvalService.getPendingApprovals(principal.getName());
        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @PatchMapping("/{approvalId}/approve")
    public ResponseEntity<ApprovalResponse> approve(@PathVariable Long approvalId, @Valid @RequestBody ApprovalDecisionRequest request, Principal principal)
    {
        ApprovalResponse response = approvalService.approve(approvalId,principal.getName(),request.getCommentText());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{approvalId}/reject")
    public ResponseEntity<ApprovalResponse> reject(@PathVariable Long approvalId, @Valid @RequestBody ApprovalDecisionRequest request, Principal principal)
    {
        ApprovalResponse response = approvalService.reject(approvalId,principal.getName(),request.getCommentText());
        return ResponseEntity.ok(response);
    }


}
