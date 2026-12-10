package com.youngchan.documentmanagement.dto;

import com.youngchan.documentmanagement.entity.Document;

import java.time.LocalDateTime;

//서버에서 클라이언트로 문서 정보를 반환하기 위한 클래스
public class DocumentResponse {
    private final Long documentId;

    private final Long authorId;

    private final String authorName;

    private final String title;

    private final String content;

    private final String status;

    private final LocalDateTime createdAt;

    private final LocalDateTime updatedAt;



    public Long getDocumentId() {
        return documentId;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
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

    public DocumentResponse(Document document)
    {
        this.documentId = document.getDocumentId();
        this.authorId = document.getAuthor().getUserId();
        this.authorName =  document.getAuthor().getUserName();
        this.title = document.getTitle();
        this.content = document.getContent();
        this.status = document.getStatus();
        this.createdAt = document.getCreatedAt();
        this.updatedAt = document.getUpdatedAt();
    }


}
