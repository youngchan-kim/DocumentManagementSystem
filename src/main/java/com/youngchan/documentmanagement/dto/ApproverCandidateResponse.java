package com.youngchan.documentmanagement.dto;

public class ApproverCandidateResponse {

    private final Long userId;
    private final String loginId;
    private final String userName;

    public  ApproverCandidateResponse(Long userId, String loginId, String userName) {
        this.userId = userId;
        this.loginId = loginId;
        this.userName = userName;
    }

    public Long getUserId() {
        return userId;
    }

    public String getLoginId() {
        return loginId;
    }

    public String getUserName() {
        return userName;
    }
}
