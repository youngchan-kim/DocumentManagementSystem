package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.dto.ApprovalResponse;
import com.youngchan.documentmanagement.exception.InvalidDocumentStatusException;
import com.youngchan.documentmanagement.repository.UserRepository;
import com.youngchan.documentmanagement.service.ApprovalService;
import com.youngchan.documentmanagement.service.DocumentService;
import com.youngchan.documentmanagement.service.UserService;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConcurrencyTest {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private String author;
    private String approver;

    private Long approverId;
    private Long documentId;

    // =========================
    // 테스트 데이터 생성
    // =========================

    @BeforeEach
    void setUp() {

        String suffix = UUID.randomUUID()
                .toString().substring(0, 8);

        author = "ct_a_" + suffix;
        approver = "ct_b_" + suffix;

        userService.registerUser(
                author,
                "test1234",
                "동시성 작성자",
                author + "@example.com");

        userService.registerUser(
                approver,
                "test1234",
                "동시성 결재자",
                approver + "@example.com");

        approverId = userRepository
                .findByLoginId(approver)
                .orElseThrow()
                .getUserId();

        documentId = documentService.createDocument(
                author,
                "동시성 테스트 문서",
                "기존 문서 내용"
        ).getDocumentId();
    }

    // =========================
    // 테스트 데이터 삭제
    // =========================

    @AfterEach
    void cleanUp() {

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {

            if (documentId != null) {

                jdbcTemplate.update(
                        "DELETE FROM APPROVALS WHERE DOCUMENT_ID = ?",
                        documentId);

                jdbcTemplate.update(
                        "DELETE FROM DOCUMENTS WHERE DOCUMENT_ID = ?",
                        documentId);
            }

            jdbcTemplate.update(
                    "DELETE FROM USERS WHERE LOGIN_ID IN (?, ?)",
                    author, approver);
        });
    }

    // =========================
    // 동시 실행 공통 메서드
    // =========================

    private List<Boolean> executeConcurrently(
            Runnable first,
            Runnable second) throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {

            Future<Boolean> firstResult =
                    executor.submit(
                            () -> executeTask(first, ready, start));

            Future<Boolean> secondResult =
                    executor.submit(
                            () -> executeTask(second, ready, start));

            assertTrue(ready.await(10, TimeUnit.SECONDS));

            start.countDown();

            return List.of(
                    firstResult.get(60, TimeUnit.SECONDS),
                    secondResult.get(60, TimeUnit.SECONDS));

        } finally {

            start.countDown();
            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(
                            60, TimeUnit.SECONDS),
                    "테스트 스레드가 종료되지 않았습니다.");
        }
    }

    private boolean executeTask(
            Runnable task,
            CountDownLatch ready,
            CountDownLatch start) throws InterruptedException {

        ready.countDown();

        if (!start.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException(
                    "동시 실행 대기 시간 초과");
        }

        try {

            task.run();
            return true;

        } catch (InvalidDocumentStatusException e) {

            return false;
        }
    }

    // =========================
    // 1. 동시 결재 요청
    // =========================

    @Test
    @DisplayName("동일 문서에 동시 결재 요청 시 한 건만 성공")
    void concurrentApprovalRequestTest() throws Exception {

        List<Boolean> results = executeConcurrently(

                () -> approvalService.createApproval(
                        documentId, approverId, author),

                () -> approvalService.createApproval(
                        documentId, approverId, author)
        );

        assertEquals(
                1L,
                results.stream().filter(Boolean::booleanValue).count());

        assertEquals(
                "PENDING",
                documentService.getDocument(
                        documentId, author).getStatus());

        List<ApprovalResponse> approvals =
                approvalService.getDocumentApprovals(
                        documentId, author);

        assertEquals(1, approvals.size());
        assertEquals("PENDING", approvals.getFirst().getStatus());
    }

    // =========================
    // 2. 동시 승인 및 반려
    // =========================

    @Test
    @DisplayName("동시 승인 및 반려 시 하나의 결재 결과만 확정")
    void concurrentDecisionTest() throws Exception {

        Long approvalId = approvalService.createApproval(
                documentId, approverId, author
        ).getApprovalId();

        List<Boolean> results = executeConcurrently(

                () -> approvalService.approve(
                        approvalId, approver, "승인합니다."),

                () -> approvalService.reject(
                        approvalId, approver, "수정이 필요합니다.")
        );

        assertEquals(
                1L,
                results.stream().filter(Boolean::booleanValue).count());

        String approvalStatus =
                approvalService.getApproval(
                        approvalId, approver).getStatus();

        String documentStatus =
                documentService.getDocument(
                        documentId, author).getStatus();

        assertTrue(
                List.of("APPROVED", "REJECTED")
                        .contains(approvalStatus));

        assertEquals(approvalStatus, documentStatus);

        assertEquals(
                results.getFirst() ? "APPROVED" : "REJECTED",
                approvalStatus);
    }

    // =========================
    // 3. 문서 수정 및 결재 요청
    // =========================

    @Test
    @DisplayName("문서 수정과 결재 요청 충돌 시 데이터 일관성 유지")
    void concurrentDocumentUpdateTest() throws Exception {

        List<Boolean> results = executeConcurrently(

                () -> documentService.updateDocument(
                        documentId,
                        author,
                        "수정된 제목",
                        "수정된 내용"),

                () -> approvalService.createApproval(
                        documentId, approverId, author)
        );

        // 결재 요청은 반드시 성공해야 한다.
        assertTrue(results.get(1));

        var document = documentService.getDocument(
                documentId, author);

        assertEquals("PENDING", document.getStatus());

        if (results.getFirst()) {

            // 수정이 먼저 완료된 경우
            assertEquals("수정된 제목", document.getTitle());
            assertEquals("수정된 내용", document.getContent());

        } else {

            // 결재 요청이 먼저 완료된 경우
            assertEquals("동시성 테스트 문서", document.getTitle());
            assertEquals("기존 문서 내용", document.getContent());
        }

        List<ApprovalResponse> approvals =
                approvalService.getDocumentApprovals(
                        documentId, author);

        assertEquals(1, approvals.size());
        assertEquals("PENDING", approvals.getFirst().getStatus());
        assertEquals(
                document.getContent(),
                approvals.getFirst().getDocumentContent());
    }

    // =========================
    // 4. 트랜잭션 롤백
    // =========================

    @Test
    @DisplayName("결재 요청 롤백 시 문서 상태 및 결재 데이터 복구")
    void approvalRollbackTest() {

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        assertThrows(IllegalStateException.class, () -> {

            transaction.executeWithoutResult(status -> {

                approvalService.createApproval(
                        documentId, approverId, author);

                // 결재 데이터 저장 이후 강제로 예외 발생
                throw new IllegalStateException(
                        "롤백 테스트용 예외");
            });
        });

        assertEquals(
                "DRAFT",
                documentService.getDocument(
                        documentId, author).getStatus());

        assertTrue(
                approvalService.getDocumentApprovals(
                        documentId, author).isEmpty());
    }
}