package com.youngchan.documentmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//문서 수정 시 전달받는 데이터를 관리하는 클래스
public class DocumentUpdateRequest {
    @NotBlank(message = "타이틀은 필수 입니다.")
    @Size(max = 200, message = "최대 200자 여야합니다.")
    private String title;

    private String content;


    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
