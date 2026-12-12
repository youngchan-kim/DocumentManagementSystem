package com.youngchan.documentmanagement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

//1.객체를 만듬
//승인에 필요한것
//어떤 문서를 결재할 것인가? 결재 대상 문서 document 와
// 문서 번호가 아닌 결재 자체의 고유번호 approvalId
//누가 결재할것인가? 지정된 결재자. 반드시 상급자일 필요는 없음 approver
//어떤 문서를 결재할 것인가
//최초 결재 상태는 무엇인가? 결재 대기? status
//결재 의견은 언제 입력하는가? 결재가 완료 전 comment
//결재 요청 레코드 생성 일시와 결재가 된 일시 craetedAt
// 결재 레코드의 마지막 수정 일시. 반드시 결재 완료 일시를 의미하지는 않음 updateAt

//1.엔티티화와 테이블연결
@Entity
@Table(name = "APPROVALS")
public class Approval {

    //2.각필드의 어노테이션 설정
    //기본키 매핑
    @Id
    //기본키 매핑 어노테이션의 전략
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "APPROVAL_ID")
    private Long approvalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "DOCUMENT_ID", nullable = false)
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "APPROVER_ID", nullable = false)
    private User approver;

    @Column(name = "STATUS", nullable = false,length = 20 )
    private String status = "PENDING";

    @Column(name = "COMMENT_TEXT", nullable = true,length = 1000)
    private String commentText;

    @Column(name ="CREATED_AT", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name ="UPDATED_AT", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    protected  Approval() {
    }
    public Approval(Document document, User approver) {
        this.document = document;
        this.approver = approver;
    }

    public Long getApprovalId() {
        return approvalId;
    }

    public Document getDocument() {
        return document;
    }

    public User getApprover() {
        return approver;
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

    public void changeStatus(String status){
        this.status = status;
    }
    public void changeCommentText(String commentText){
        this.commentText = commentText;
    }
}
