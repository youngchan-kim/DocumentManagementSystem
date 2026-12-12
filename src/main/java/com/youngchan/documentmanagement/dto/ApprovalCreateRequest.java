package com.youngchan.documentmanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// 클라이언트에서 결재 요청에 필요한 정보를 전달받는다.
// 결재 요청에 필요한 정보는 문서 번호와 결재자 번호이다.
// 작성자의 loginId는 Principal을 통해 가져온다.
//public Approval createApproval(
//        Long documentId,
//        Long approverId,
//        String loginId)
//loginId는 Principal로 얻을 수 있음
public class ApprovalCreateRequest {


    @NotNull(message = "문서 번호는 필수입니다.")
    @Positive(message = "문서 번호는 양수여야 합니다.")
    private Long documentId;

    @NotNull(message = "결재 번호는 필수입니다.")
    @Positive(message = "결재 문서 번호는 양수여야 합니다.")
    private Long approverId;

    public Long getDocumentId() {
        return documentId;
    }

    public Long getApproverId() {
        return approverId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public void setApproverId(Long approverId) {
        this.approverId = approverId;
    }
}
