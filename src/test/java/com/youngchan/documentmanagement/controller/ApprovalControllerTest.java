package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.dto.ApprovalResponse;
import com.youngchan.documentmanagement.entity.*;
import com.youngchan.documentmanagement.repository.*;
import com.youngchan.documentmanagement.service.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApprovalControllerTest {
    @Autowired ApprovalService approvalService;
    @Autowired UserService userService;
    @Autowired UserRepository userRepository;
    @Autowired DocumentRepository documentRepository;
    @Autowired ApprovalRepository approvalRepository;
    @PersistenceContext EntityManager entityManager;
    private static final String AUTHOR = "approvalTestAuthor";
    private static final String APPROVER = "approvalTestApprover";
    private static final String OTHER = "approvalTestOther";
    private User author, approver;
    private Document document;

    @BeforeEach
    void setup() {
        for (String login : new String[]{AUTHOR, APPROVER, OTHER}) {
            userService.registerUser(login, "test1234", login, login + "@example.com");
        }
        author = userRepository.findByLoginId(AUTHOR).orElseThrow();
        approver = userRepository.findByLoginId(APPROVER).orElseThrow();
        document = documentRepository.save(new Document(author, "결재 테스트", "테스트 본문"));
        entityManager.flush();
    }

    private ApprovalResponse createTestApproval() {
        return approvalService.createApproval(document.getDocumentId(), approver.getUserId(), AUTHOR);
    }

    private Approval reloadApproval(Long id) {
        entityManager.flush();
        entityManager.clear();
        return approvalRepository.findById(id).orElseThrow();
    }
    @Autowired MockMvc mvc;
    private static final String URL = "/api/approvals";
    private String createBody() {
        return "{\"documentId\":" + document.getDocumentId() + ",\"approverId\":" + approver.getUserId() + "}";
    }

    @Test
    void createApproval() throws Exception {
        mvc.perform(post(URL).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(createBody()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.approvalId").isNumber()).andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void missingFields() throws Exception {
        mvc.perform(post(URL).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void negativeIds() throws Exception {
        mvc.perform(post(URL).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"documentId\":-1,\"approverId\":-1}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void createWithoutPermission() throws Exception {
        mvc.perform(post(URL).with(user(OTHER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(createBody())).andExpect(status().isForbidden());
    }

    @Test
    void duplicateApproval() throws Exception {
        createTestApproval();
        mvc.perform(post(URL).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(createBody())).andExpect(status().isConflict());
    }

    @Test
    void missingApprover() throws Exception {
        mvc.perform(post(URL).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"documentId\":" + document.getDocumentId() + ",\"approverId\":9223372036854775807}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void missingDocument() throws Exception {
        mvc.perform(post(URL).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"documentId\":9223372036854775807,\"approverId\":" + approver.getUserId() + "}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void getApprovalByAuthor() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(get(URL + "/{id}", id).with(user(AUTHOR)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.documentContent").value("테스트 본문"));
    }

    @Test
    void getApprovalByApprover() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(get(URL + "/{id}", id).with(user(APPROVER)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.documentContent").value("테스트 본문"));
    }

    @Test
    void getApprovalByOther() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(get(URL + "/{id}", id).with(user(OTHER)))
            .andExpect(status().isForbidden());
    }

    @Test
    void missingApproval() throws Exception {
        mvc.perform(get(URL + "/{id}", Long.MAX_VALUE).with(user(AUTHOR))).andExpect(status().isNotFound());
    }

    @Test
    void documentApprovals() throws Exception {
        createTestApproval();
        mvc.perform(get(URL + "/documents/{id}", document.getDocumentId()).with(user(AUTHOR))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void documentApprovalsForbidden() throws Exception {
        createTestApproval();
        mvc.perform(get(URL + "/documents/{id}", document.getDocumentId()).with(user(APPROVER))).andExpect(status().isForbidden());
    }

    @Test
    void pendingApprovals() throws Exception {
        createTestApproval();
        mvc.perform(get(URL + "/pending").with(user(APPROVER))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(URL + "/pending").with(user(OTHER))).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void approve() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(patch(URL + "/{id}/approve", id).with(user(APPROVER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void reject() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(patch(URL + "/{id}/reject", id).with(user(APPROVER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"commentText\":\"수정 필요\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    void rejectWithoutComment() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(patch(URL + "/{id}/reject", id).with(user(APPROVER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void approveWithoutPermission() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(patch(URL + "/{id}/approve", id).with(user(AUTHOR)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void rejectWithoutPermission() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(patch(URL + "/{id}/reject", id).with(user(OTHER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"commentText\":\"반려\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void longComment() throws Exception {
        Long id = createTestApproval().getApprovalId();
        mvc.perform(patch(URL + "/{id}/approve", id).with(user(APPROVER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"commentText\":\"" + "a".repeat(1001) + "\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void alreadyApproved() throws Exception {
        Long id = createTestApproval().getApprovalId();
        approvalService.approve(id, APPROVER, null);
        mvc.perform(patch(URL + "/{id}/approve", id).with(user(APPROVER)).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isConflict());
    }

    @Test
    void unauthenticated() throws Exception {
        mvc.perform(get(URL + "/pending")).andExpect(status().is3xxRedirection());
    }

    @Test
    void missingCsrf() throws Exception {
        mvc.perform(post(URL).with(user(AUTHOR)).contentType(MediaType.APPLICATION_JSON).content(createBody())).andExpect(status().isForbidden());
    }
}
