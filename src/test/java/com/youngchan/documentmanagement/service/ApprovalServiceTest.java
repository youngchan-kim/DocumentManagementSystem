package com.youngchan.documentmanagement.service;

import com.youngchan.documentmanagement.dto.ApprovalResponse;
import com.youngchan.documentmanagement.entity.*;
import com.youngchan.documentmanagement.repository.*;
import com.youngchan.documentmanagement.exception.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ApprovalServiceTest {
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
            userService.registerUser(
                    login,
                    "test1234",
                    login,
                    login + "@example.com");
        }

        // DB에 변경사항 반영
        entityManager.flush();

        // 영속성 컨텍스트 초기화
        entityManager.clear();

        // DB 기본값이 반영된 사용자 재조회
        author = userRepository.findByLoginId(AUTHOR)
                .orElseThrow();

        approver = userRepository.findByLoginId(APPROVER)
                .orElseThrow();

        document = documentRepository.save(
                new Document(author, "결재 테스트", "테스트 본문"));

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

    @Test
    void createApproval() {
        ApprovalResponse response = createTestApproval();
        assertNotNull(response.getApprovalId());
        assertEquals("테스트 본문", response.getDocumentContent());
        assertNotNull(response.getCreatedAt());
        Approval saved = reloadApproval(response.getApprovalId());
        assertEquals("PENDING", saved.getStatus());
        assertEquals("PENDING", saved.getDocument().getStatus());
        assertEquals(document.getDocumentId(), saved.getDocument().getDocumentId());
        assertEquals(approver.getUserId(), saved.getApprover().getUserId());
        assertNull(saved.getCommentText());
    }

    @Test
    void createApprovalWithoutPermission() {
        assertThrows(AccessDeniedException.class, () -> approvalService.createApproval(document.getDocumentId(), approver.getUserId(), OTHER));
    }

    @Test
    void createDuplicateApproval() {
        createTestApproval();
        assertThrows(InvalidDocumentStatusException.class, this::createTestApproval);
    }

    @Test
    void createApprovalForApprovedDocument() {
        document.changeStatus("APPROVED");
        entityManager.flush();
        assertThrows(InvalidDocumentStatusException.class, this::createTestApproval);
    }

    @Test
    void getApprovalByAuthor() {
        Long id = createTestApproval().getApprovalId();
        ApprovalResponse response = approvalService.getApproval(id, AUTHOR);
        assertEquals(id, response.getApprovalId());
        assertEquals("테스트 본문", response.getDocumentContent());
    }

    @Test
    void getApprovalByApprover() {
        Long id = createTestApproval().getApprovalId();
        ApprovalResponse response = approvalService.getApproval(id, APPROVER);
        assertEquals(id, response.getApprovalId());
        assertEquals("테스트 본문", response.getDocumentContent());
    }

    @Test
    void getApprovalWithoutPermission() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(AccessDeniedException.class, () -> approvalService.getApproval(id, OTHER));
    }

    @Test
    void getDocumentApprovals() {
        Long id = createTestApproval().getApprovalId();
        var list = approvalService.getDocumentApprovals(document.getDocumentId(), AUTHOR);
        assertEquals(1, list.size());
        assertEquals(id, list.get(0).getApprovalId());
    }

    @Test
    void getEmptyDocumentApprovals() {
        assertTrue(approvalService.getDocumentApprovals(document.getDocumentId(), AUTHOR).isEmpty());
    }

    @Test
    void getDocumentApprovalsWithoutPermission() {
        assertThrows(AccessDeniedException.class, () -> approvalService.getDocumentApprovals(document.getDocumentId(), APPROVER));
    }

    @Test
    void getPendingApprovals() {
        Long id = createTestApproval().getApprovalId();
        var list = approvalService.getPendingApprovals(APPROVER);
        assertEquals(1, list.size());
        assertEquals(id, list.get(0).getApprovalId());
        assertTrue(approvalService.getPendingApprovals(OTHER).isEmpty());
        assertTrue(approvalService.getPendingApprovals(AUTHOR).isEmpty());
    }

    @Test
    void excludeApprovedFromPendingApprovals() {
        Long id = createTestApproval().getApprovalId();
        approvalService.approve(id, APPROVER, "승인");
        reloadApproval(id);
        assertTrue(approvalService.getPendingApprovals(APPROVER).isEmpty());
    }

    @Test
    void approve() {
        Long id = createTestApproval().getApprovalId();
        ApprovalResponse response = approvalService.approve(id, APPROVER, "승인합니다.");
        assertEquals("APPROVED", response.getStatus());
        Approval saved = reloadApproval(id);
        assertEquals("APPROVED", saved.getStatus());
        assertEquals("APPROVED", saved.getDocument().getStatus());
        assertEquals("승인합니다.", saved.getCommentText());
    }

    @Test
    void approveWithoutComment() {
        Long id = createTestApproval().getApprovalId();
        ApprovalResponse response = approvalService.approve(id, APPROVER, null);
        assertEquals("APPROVED", response.getStatus());
        Approval saved = reloadApproval(id);
        assertEquals("APPROVED", saved.getStatus());
        assertEquals("APPROVED", saved.getDocument().getStatus());
        assertEquals(null, saved.getCommentText());
    }

    @Test
    void reject() {
        Long id = createTestApproval().getApprovalId();
        ApprovalResponse response = approvalService.reject(id, APPROVER, "수정 필요");
        assertEquals("REJECTED", response.getStatus());
        Approval saved = reloadApproval(id);
        assertEquals("REJECTED", saved.getStatus());
        assertEquals("REJECTED", saved.getDocument().getStatus());
        assertEquals("수정 필요", saved.getCommentText());
    }

    @Test
    void approveWithoutPermission() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(AccessDeniedException.class, () -> approvalService.approve(id, AUTHOR, null));
    }

    @Test
    void approveWithLongComment() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(IllegalArgumentException.class, () -> approvalService.approve(id, APPROVER, "a".repeat(1001)));
    }

    @Test
    void rejectWithoutComment() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(IllegalArgumentException.class, () -> approvalService.reject(id, APPROVER, null));
    }

    @Test
    void rejectWithBlankComment() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(IllegalArgumentException.class, () -> approvalService.reject(id, APPROVER, "   "));
    }

    @Test
    void rejectWithLongComment() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(IllegalArgumentException.class, () -> approvalService.reject(id, APPROVER, "a".repeat(1001)));
    }

    @Test
    void rejectWithoutPermission() {
        Long id = createTestApproval().getApprovalId();
        assertThrows(AccessDeniedException.class, () -> approvalService.reject(id, OTHER, "반려"));
    }

    @Test
    void approveAlreadyApproved() {
        Long id = createTestApproval().getApprovalId();
        approvalService.approve(id, APPROVER, null);
        assertThrows(InvalidDocumentStatusException.class, () -> approvalService.approve(id, APPROVER, "의견"));
    }

    @Test
    void rejectAlreadyApproved() {
        Long id = createTestApproval().getApprovalId();
        approvalService.approve(id, APPROVER, null);
        assertThrows(InvalidDocumentStatusException.class, () -> approvalService.reject(id, APPROVER, "의견"));
    }
}
