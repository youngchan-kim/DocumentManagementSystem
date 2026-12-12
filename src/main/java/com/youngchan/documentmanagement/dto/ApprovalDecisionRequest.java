package com.youngchan.documentmanagement.dto;

import jakarta.validation.constraints.Size;

//public Approval approve(
//        Long approvalId,
//        String loginId,
//        String commentText)
//public Approval reject(
//        Long approvalId,
//        String loginId,
//        String commentText)
//Long approvalId는 URL의 PathVariable로 처리 할수 있음
// String loginId은  Principal로 처리가능
//content만 있으면됨
// 결재 결정 요청
public class ApprovalDecisionRequest {

    @Size(max = 1000, message = "1000자를 초과할 수 없습니다.")
    private String commentText;

    public String getCommentText() {
        return commentText;
    }

    public void setCommentText(String commentText) {
        this.commentText = commentText;
    }
}
