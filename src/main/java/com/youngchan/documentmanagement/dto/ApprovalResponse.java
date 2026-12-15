package com.youngchan.documentmanagement.dto;

import com.youngchan.documentmanagement.entity.Approval;

import java.time.LocalDateTime;

//응답 DTO는 외부에서
//Approval Entity를 클라이언트에 직접 반환하지 않고, 필요한 정보만 DTO로 변환하여 전달
public class ApprovalResponse {

    private final Long approvalId; //approval.getApprovalId()

    private final Long documentId; //approval.getDocument().getDocumentId()

    private final String documentTitle; //approval.getDocument().getTitle()

    private final String documentContent;

    private final Long authorId; //Document → Author → UserId

    private final String authorName; //Document → Author → UserName

    private final Long approverId; //Approver → UserId

    private final String approverName; //Approver → UserName

    private final String status; //approval.getStatus()

    private final String commentText; //approval.getCommentText()

    private final LocalDateTime createdAt; //approval.getCreatedAt()

    private final LocalDateTime updatedAt; //approval.getUpdatedAt()

    private final String approverLoginId;

    public String getApproverLoginId() {
        return approverLoginId;
    }
    public Long getApprovalId() {
        return approvalId;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public String getDocumentTitle() {
        return documentTitle;
    }
    public String getDocumentContent() { return documentContent;}
    public Long getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public Long getApproverId() {
        return approverId;
    }

    public String getApproverName() {
        return approverName;
    }

    public String getStatus() {
        return status;
    }

    public String getCommentText() {
        return commentText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public ApprovalResponse (Approval  approval)
    {
        this.approvalId = approval.getApprovalId();
        this.documentId = approval.getDocument().getDocumentId();
        this.documentTitle = approval.getDocument().getTitle();
        this.documentContent = approval.getDocument().getContent();
        this.authorId = approval.getDocument().getAuthor().getUserId();
        this.authorName = approval.getDocument().getAuthor().getUserName();
        this.approverId = approval.getApprover().getUserId();
        this.approverName = approval.getApprover().getUserName();
        this.status = approval.getStatus();
        this.commentText = approval.getCommentText();
        this.createdAt = approval.getCreatedAt();
        this.updatedAt = approval.getUpdatedAt();
        this.approverLoginId = approval.getApprover().getLoginId();
    }

}
