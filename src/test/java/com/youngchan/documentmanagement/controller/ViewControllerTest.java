package com.youngchan.documentmanagement.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
class ViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // =========================
    // 로그인 및 회원가입 화면
    // =========================

    @Test
    @DisplayName("비로그인 사용자 로그인 화면 접근 성공")
    void loginPageTest() throws Exception {

        mockMvc.perform(get("/login")
                        .with(anonymous()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    @Test
    @DisplayName("비로그인 사용자 회원가입 화면 접근 성공")
    void registerPageTest() throws Exception {

        mockMvc.perform(get("/register")
                        .with(anonymous()))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    // =========================
    // 문서 목록 화면
    // =========================

    @Test
    @DisplayName("로그인 사용자 문서 목록 화면 접근 성공")
    void documentListPageTest() throws Exception {

        mockMvc.perform(get("/documents")
                        .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(view().name("documents/list"))
                .andExpect(model().attribute("loginId", "testuser"));
    }

    // =========================
    // 문서 작성 화면
    // =========================

    @Test
    @DisplayName("로그인 사용자 문서 작성 화면 접근 성공")
    void documentCreatePageTest() throws Exception {

        mockMvc.perform(get("/documents/create")
                        .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(view().name("documents/create"))
                .andExpect(model().attribute("loginId", "testuser"));
    }

    // =========================
    // 문서 상세 화면
    // =========================

    @Test
    @DisplayName("문서 상세 화면 접근 및 문서 ID 전달 성공")
    void documentDetailPageTest() throws Exception {

        mockMvc.perform(get("/documents/1")
                        .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(view().name("documents/detail"))
                .andExpect(model().attribute("loginId", "testuser"))
                .andExpect(model().attribute("documentId", 1L));
    }

    // =========================
    // 문서 수정 화면
    // =========================

    @Test
    @DisplayName("문서 수정 화면 접근 및 문서 ID 전달 성공")
    void documentEditPageTest() throws Exception {

        mockMvc.perform(get("/documents/1/edit")
                        .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(view().name("documents/edit"))
                .andExpect(model().attribute("loginId", "testuser"))
                .andExpect(model().attribute("documentId", 1L));
    }

    // =========================
    // 비인증 사용자 접근 제한
    // =========================

    @Test
    @DisplayName("비로그인 사용자 문서 목록 접근 차단")
    void anonymousDocumentListTest() throws Exception {

        mockMvc.perform(get("/documents")
                        .with(anonymous()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("비로그인 사용자 문서 작성 접근 차단")
    void anonymousDocumentCreateTest() throws Exception {

        mockMvc.perform(get("/documents/create")
                        .with(anonymous()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("비로그인 사용자 문서 상세 접근 차단")
    void anonymousDocumentDetailTest() throws Exception {

        mockMvc.perform(get("/documents/1")
                        .with(anonymous()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("비로그인 사용자 문서 수정 접근 차단")
    void anonymousDocumentEditTest() throws Exception {

        mockMvc.perform(get("/documents/1/edit")
                        .with(anonymous()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // =========================
    // 잘못된 URL 요청
    // =========================

    @Test
    @DisplayName("잘못된 문서 ID 요청 차단")
    void invalidDocumentIdTest() throws Exception {

        mockMvc.perform(get("/documents/abc")
                        .with(user("testuser")))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    // =========================
    // 로그아웃
    // =========================

    @Test
    @DisplayName("로그아웃 성공 및 리다이렉트 확인")
    void logoutTest() throws Exception {

        mockMvc.perform(post("/logout")
                        .with(user("testuser"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    @DisplayName("CSRF 토큰 없는 로그아웃 요청 차단")
    void logoutWithoutCsrfTest() throws Exception {

        mockMvc.perform(post("/logout")
                        .with(user("testuser")))
                .andExpect(status().isForbidden());
    }
    // =========================
// 전자결재 화면
// =========================

    @Test
    @DisplayName("결재 대기 목록 화면 접근 성공")
    void approvalPendingPageTest() throws Exception {

        mockMvc.perform(get("/approvals/pending")
                        .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(view().name("approvals/pending"))
                .andExpect(model().attribute("loginId", "testuser"));
    }

    @Test
    @DisplayName("결재 상세 화면 접근 및 결재 ID 전달 성공")
    void approvalDetailPageTest() throws Exception {

        mockMvc.perform(get("/approvals/1")
                        .with(user("testuser")))
                .andExpect(status().isOk())
                .andExpect(view().name("approvals/detail"))
                .andExpect(model().attribute("loginId", "testuser"))
                .andExpect(model().attribute("approvalId", 1L));
    }

    @Test
    @DisplayName("비로그인 사용자 결재 대기 목록 접근 차단")
    void anonymousApprovalPendingTest() throws Exception {

        mockMvc.perform(get("/approvals/pending")
                        .with(anonymous()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("비로그인 사용자 결재 상세 접근 차단")
    void anonymousApprovalDetailTest() throws Exception {

        mockMvc.perform(get("/approvals/1")
                        .with(anonymous()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("잘못된 결재 ID 요청 차단")
    void invalidApprovalIdTest() throws Exception {

        mockMvc.perform(get("/approvals/abc")
                        .with(user("testuser")))
                .andExpect(status().isBadRequest());
    }
}