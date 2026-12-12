package com.youngchan.documentmanagement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "DOCUMENTS")
public class Document {

    //기본키 매핑
    @Id
    //기본키 매핑 어노테이션 IDENTITY 전략은 기본키 생성을 데이터베이스에 위임한다.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DOCUMENT_ID")
    private Long documentId;

    //optional = false : 연관된 User 객체가 반드시 존재해야 함
    //optional = true : 연관된 User 객체가 없어도 됨
    //fetch = FetchType.LAZY : 지연 로딩(Lazy Loading) 전략
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "AUTHOR_ID", nullable = false)
    private User author;

    @Column(name ="TITLE", nullable = false, length = 200)
    private String title;

    @Lob //CLOB문서 본문 매핑
    @Column(name = "CONTENT")
    //--CONTENT CLOB , --문서 본문 CLOB은 긴 문서 본문을 저장할 때 사용하는 Oracle 자료형
    private String content;

    @Column(name = "STATUS",nullable = false, length = 20)
    private String status = "DRAFT";

    @Column(name = "CREATED_AT", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    protected Document() {}

    public Document(User author, String title, String content) {
        this.author = author;
        this.title = title;
        this.content = content;
    }
    //Getter & Setter
    public Long getDocumentId() {
        return documentId;
    }

    public User getAuthor() {
        return author;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    public void changeContent(String content){
        this.content = content;
    }
    public void changeStatus(String status){
        this.status = status;
    }
}
//- @ManyToOne — 사용자와 문서의 다대일 관계
//- @JoinColumn — AUTHOR_ID 외래키 연결
//- @Lob — CLOB 문서 본문 매핑
//Document Entity 요구사항
//Oracle의 DOCUMENTS 테이블과 Java 객체를 매핑하고, 이후 문서 생성·조회·수정·삭제 기능에서 사용할 Entity를 구현