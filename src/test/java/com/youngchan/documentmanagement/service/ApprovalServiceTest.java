
package com.youngchan.documentmanagement.service;

import com.youngchan.documentmanagement.entity.Approval;
import com.youngchan.documentmanagement.entity.Document;
import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.exception.InvalidDocumentStatusException;
import com.youngchan.documentmanagement.repository.ApprovalRepository;
import com.youngchan.documentmanagement.repository.DocumentRepository;
import com.youngchan.documentmanagement.repository.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ApprovalServiceTest {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ApprovalRepository approvalRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private User author;
    private User approver;
    private User otherUser;
    private Document document;

    private static final String AUTHOR = "approvalSvcAuthor";
    private static final String APPROVER = "approvalSvcApprover";
    private static final String OTHER_USER = "approvalSvcOther";

    // 각 테스트 실행 전 사용자 및 문서 생성
    @BeforeEach
    public void setup() {

        userService.registerUser(
                AUTHOR, "test1234", "작성자",
                "approvalsvcauthor@example.com");

        userService.registerUser(
                APPROVER, "test1234", "결재자",
                "approvalsvcapprover@example.com");

        userService.registerUser(
                OTHER_USER, "test1234", "일반 사용자",
                "approvalsvcother@example.com");

        author = userRepository.findByLoginId(AUTHOR)
                .orElseThrow();

        approver = userRepository.findByLoginId(APPROVER)
                .orElseThrow();

        otherUser = userRepository.findByLoginId(OTHER_USER)
                .orElseThrow();

        document = documentRepository.save(
                new Document(author, "결재 테스트 문서", "테스트 내용"));

        entityManager.flush();
    }

    // 반복적으로 사용하는 결재 요청 기능
    private Approval createTestApproval() {

        return approvalService.createApproval(
                document.getDocumentId(),
                approver.getUserId(),
                AUTHOR);
    }

    // DB에 반영한 후 영속성 컨텍스트를 초기화하고 재조회
    private Approval reloadApproval(Long approvalId) {

        entityManager.flush();
        entityManager.clear();

        return approvalRepository.findById(approvalId)
                .orElseThrow();
    }


    // ==============================
    // 1. 결재 요청 테스트
    // ==============================

    // 정상적인 결재 요청
    @Test
    public void createApproval() {

        Approval approval = createTestApproval();

        Approval savedApproval =
                reloadApproval(approval.getApprovalId());

        assertNotNull(savedApproval.getApprovalId());
        assertEquals("PENDING", savedApproval.getStatus());
        assertEquals("PENDING",
                savedApproval.getDocument().getStatus());

        assertEquals(document.getDocumentId(),
                savedApproval.getDocument().getDocumentId());

        assertEquals(approver.getUserId(),
                savedApproval.getApprover().getUserId());

        assertNull(savedApproval.getCommentText());
    }

    // 작성자가 아닌 사용자의 결재 요청 차단
    @Test
    public void createApprovalWithoutPermission() {

        assertThrows(AccessDeniedException.class, () ->
                approvalService.createApproval(
                        document.getDocumentId(),
                        approver.getUserId(),
                        OTHER_USER));
    }

    // 중복 결재 요청 차단
    @Test
    public void createDuplicateApproval() {

        createTestApproval();

        assertThrows(InvalidDocumentStatusException.class,
                () -> createTestApproval());
    }

    // 이미 승인된 문서의 결재 요청 차단
    @Test
    public void createApprovalForApprovedDocument() {

        document.changeStatus("APPROVED");

        entityManager.flush();

        assertThrows(InvalidDocumentStatusException.class,
                () -> createTestApproval());
    }


    // ==============================
    // 2. 결재 상세 조회 테스트
    // ==============================

    // 작성자의 결재 상세 조회
    @Test
    public void getApprovalByAuthor() {

        Approval approval = createTestApproval();

        Approval result = approvalService.getApproval(
                approval.getApprovalId(), AUTHOR);

        assertEquals(approval.getApprovalId(),
                result.getApprovalId());
    }

    // 지정된 결재자의 결재 상세 조회
    @Test
    public void getApprovalByApprover() {

        Approval approval = createTestApproval();

        Approval result = approvalService.getApproval(
                approval.getApprovalId(), APPROVER);

        assertEquals(approval.getApprovalId(),
                result.getApprovalId());
    }

    // 관계없는 사용자의 결재 상세 조회 차단
    @Test
    public void getApprovalWithoutPermission() {

        Approval approval = createTestApproval();

        assertThrows(AccessDeniedException.class, () ->
                approvalService.getApproval(
                        approval.getApprovalId(), OTHER_USER));
    }


    // ==============================
    // 3. 문서별 결재 내역 조회 테스트
    // ==============================

    // 작성자의 문서별 결재 내역 조회
    @Test
    public void getDocumentApprovals() {

        Approval approval = createTestApproval();

        List<Approval> result =
                approvalService.getDocumentApprovals(
                        document.getDocumentId(), AUTHOR);

        assertEquals(1, result.size());

        assertEquals(approval.getApprovalId(),
                result.get(0).getApprovalId());
    }

    // 결재 내역이 없는 문서 조회
    @Test
    public void getEmptyDocumentApprovals() {

        List<Approval> result =
                approvalService.getDocumentApprovals(
                        document.getDocumentId(), AUTHOR);

        assertTrue(result.isEmpty());
    }

    // 작성자가 아닌 사용자의 전체 결재 내역 조회 차단
    @Test
    public void getDocumentApprovalsWithoutPermission() {

        createTestApproval();

        assertThrows(AccessDeniedException.class, () ->
                approvalService.getDocumentApprovals(
                        document.getDocumentId(), APPROVER));
    }


    // ==============================
    // 4. 결재 대기 목록 조회 테스트
    // ==============================

    // 자신에게 요청된 결재만 조회
    @Test
    public void getPendingApprovals() {

        Approval approval = createTestApproval();

        List<Approval> result =
                approvalService.getPendingApprovals(APPROVER);

        assertEquals(1, result.size());

        assertEquals(approval.getApprovalId(),
                result.get(0).getApprovalId());

        assertTrue(approvalService
                .getPendingApprovals(OTHER_USER).isEmpty());

        assertTrue(approvalService
                .getPendingApprovals(AUTHOR).isEmpty());
    }

    // 승인 완료된 결재는 대기 목록에서 제외
    @Test
    public void excludeApprovedFromPendingApprovals() {

        Approval approval = createTestApproval();

        approvalService.approve(
                approval.getApprovalId(), APPROVER, "승인");

        entityManager.flush();
        entityManager.clear();

        assertTrue(approvalService
                .getPendingApprovals(APPROVER).isEmpty());
    }


    // ==============================
    // 5. 결재 승인 테스트
    // ==============================

    // 정상적인 결재 승인
    @Test
    public void approve() {

        Approval approval = createTestApproval();

        approvalService.approve(
                approval.getApprovalId(),
                APPROVER,
                "승인합니다.");

        Approval savedApproval =
                reloadApproval(approval.getApprovalId());

        assertEquals("APPROVED", savedApproval.getStatus());

        assertEquals("APPROVED",
                savedApproval.getDocument().getStatus());

        assertEquals("승인합니다.",
                savedApproval.getCommentText());
    }

    // 승인 의견 없이 결재 승인
    @Test
    public void approveWithoutComment() {

        Approval approval = createTestApproval();

        approvalService.approve(
                approval.getApprovalId(), APPROVER, null);

        Approval savedApproval =
                reloadApproval(approval.getApprovalId());

        assertEquals("APPROVED", savedApproval.getStatus());

        assertEquals("APPROVED",
                savedApproval.getDocument().getStatus());

        assertNull(savedApproval.getCommentText());
    }

    // 지정된 결재자가 아닌 사용자의 승인 차단
    @Test
    public void approveWithoutPermission() {

        Approval approval = createTestApproval();

        assertThrows(AccessDeniedException.class, () ->
                approvalService.approve(
                        approval.getApprovalId(),
                        AUTHOR,
                        "승인합니다."));
    }

    // 이미 승인된 결재의 재승인 차단
    @Test
    public void approveAlreadyApproved() {

        Approval approval = createTestApproval();

        approvalService.approve(
                approval.getApprovalId(), APPROVER, "승인");

        assertThrows(InvalidDocumentStatusException.class, () ->
                approvalService.approve(
                        approval.getApprovalId(),
                        APPROVER,
                        "다시 승인"));
    }

    // 승인 의견 최대 길이 초과 차단
    @Test
    public void approveWithLongComment() {

        Approval approval = createTestApproval();

        String comment = "a".repeat(1001);

        assertThrows(IllegalArgumentException.class, () ->
                approvalService.approve(
                        approval.getApprovalId(),
                        APPROVER,
                        comment));
    }


    // ==============================
    // 6. 결재 반려 테스트
    // ==============================

    // 정상적인 결재 반려
    @Test
    public void reject() {

        Approval approval = createTestApproval();

        approvalService.reject(
                approval.getApprovalId(),
                APPROVER,
                "문서 수정이 필요합니다.");

        Approval savedApproval =
                reloadApproval(approval.getApprovalId());

        assertEquals("REJECTED", savedApproval.getStatus());

        assertEquals("REJECTED",
                savedApproval.getDocument().getStatus());

        assertEquals("문서 수정이 필요합니다.",
                savedApproval.getCommentText());
    }

    // 반려 사유가 null인 경우 차단
    @Test
    public void rejectWithoutComment() {

        Approval approval = createTestApproval();

        assertThrows(IllegalArgumentException.class, () ->
                approvalService.reject(
                        approval.getApprovalId(),
                        APPROVER,
                        null));
    }

    // 반려 사유가 공백인 경우 차단
    @Test
    public void rejectWithBlankComment() {

        Approval approval = createTestApproval();

        assertThrows(IllegalArgumentException.class, () ->
                approvalService.reject(
                        approval.getApprovalId(),
                        APPROVER,
                        "   "));
    }

    // 반려 사유 최대 길이 초과 차단
    @Test
    public void rejectWithLongComment() {

        Approval approval = createTestApproval();

        String comment = "a".repeat(1001);

        assertThrows(IllegalArgumentException.class, () ->
                approvalService.reject(
                        approval.getApprovalId(),
                        APPROVER,
                        comment));
    }

    // 지정된 결재자가 아닌 사용자의 반려 차단
    @Test
    public void rejectWithoutPermission() {

        Approval approval = createTestApproval();

        assertThrows(AccessDeniedException.class, () ->
                approvalService.reject(
                        approval.getApprovalId(),
                        OTHER_USER,
                        "반려합니다."));
    }

    // 이미 승인된 결재의 반려 차단
    @Test
    public void rejectAlreadyApproved() {

        Approval approval = createTestApproval();

        approvalService.approve(
                approval.getApprovalId(), APPROVER, "승인");

        assertThrows(InvalidDocumentStatusException.class, () ->
                approvalService.reject(
                        approval.getApprovalId(),
                        APPROVER,
                        "반려합니다."));
    }
}

//private Approval createTestApproval() {
//    return approvalService.createApproval(
//            document.getDocumentId(),
//            approver.getUserId(),
//            AUTHOR);
//}
//테스트 공용 메서드

//assertThrows(AccessDeniedException.class, () ->
//        approvalService.approve(
//                approval.getApprovalId(),
//                AUTHOR,
//                "승인합니다."));
// 특정 상황에서 예상한 예외가 발생하는지 검증하는 기술
//예외가 발생해야 정상인 테스트 임
//예외가 발생하지 않거나 다른 종류의 예외가 발생하면 테스트가 실패

//Dirty Checking 검증
//entityManager.flush();
//entityManager.clear();
//
//return approvalRepository.findById(approvalId)
//        .orElseThrow();
//Service에서 별도의 save()를 호출하지 않아도 상태 변경이 실제 DB에 반영되는지 검증하기 위해 사용