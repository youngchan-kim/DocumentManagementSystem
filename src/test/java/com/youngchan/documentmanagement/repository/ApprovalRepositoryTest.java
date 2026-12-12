package com.youngchan.documentmanagement.repository;

import com.youngchan.documentmanagement.entity.Approval;
import com.youngchan.documentmanagement.entity.Document;
import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.service.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class ApprovalRepositoryTest {

    @Autowired
    public  UserRepository userRepository;
    @Autowired
    public  ApprovalRepository approvalRepository;
    @Autowired
    public  DocumentRepository documentRepository;
    @Autowired
    public UserService userService;

    @PersistenceContext
    EntityManager entityManager;

    private User author;
    private User approver;
    private Document document;

    //- 테스트 문서와 결재자를 이용해 Approval 객체를 생성한다.
    //- Repository를 통해 저장한다.
    //- flush()와 clear()를 실행한다.
    //- 결재 고유번호를 이용해 DB에서 다시 조회한다.
    //- 저장된 데이터가 예상한 값과 일치하는지 검증한다.

    @BeforeEach
    public void setup(){
        // 작성자 회원가입

        userService.registerUser(
                "approvalAuthor",
                "test1234",
                "테스트 작성자",
                "approvalauthor@example.com"
        );



        // 결재자 회원가입
        userService.registerUser(
                "approvalApprover",
                "test1234",
                "테스트 결재자",
                "approvalapprover@example.com"
        );

        author = userRepository.findByLoginId("approvalAuthor")
                .orElseThrow(()-> new RuntimeException("author을를 찾을 수 없습니다."));
        approver = userRepository.findByLoginId("approvalApprover")
                .orElseThrow(()-> new RuntimeException("approver을를 찾을 수 없습니다."));


        document = documentRepository.save(new Document(author, "approvaldocument","test"));
    }

    @Test
    public void saveApproval()
    {
        Approval approval = new Approval (document, approver);
        approvalRepository.save(approval);

        entityManager.flush();
        entityManager.clear();


        Approval savedapproval = approvalRepository.findById(approval.getApprovalId())
                .orElseThrow(()->new RuntimeException("결재 정보가 존재하지 않습니다."));
        assertEquals("PENDING", savedapproval.getStatus());
        assertNotNull(savedapproval.getApprovalId());
        assertEquals(document.getDocumentId(), savedapproval.getDocument().getDocumentId());
        assertEquals(approver.getUserId(), savedapproval.getApprover().getUserId());
        assertNull(savedapproval.getCommentText());
        assertNotNull(savedapproval.getCreatedAt());
        assertNotNull(savedapproval.getUpdatedAt());
    }

    //- 테스트 문서에 대한 결재 데이터를 생성하고 저장한다.
    //- 해당 문서의 전체 결재 내역을 조회한다.
    //- 조회된 결재 데이터의 개수가 1개인지 검증한다.
    //- 조회된 결재 고유번호가 저장한 결재 고유번호와 일치하는지 검증한다.
    @Test
    public void findByDocument()
    {
        Approval approval = new Approval (document, approver);
        approvalRepository.save(approval);

        entityManager.flush();
        entityManager.clear();

        List<Approval> approvalList = approvalRepository.findByDocument(document);
        assertEquals(1,approvalList.size());
        assertEquals(approval.getApprovalId() ,approvalList.get(0).getApprovalId()) ;
    }

    // 결재자별 결재 목록 조회
    @Test
    public void findByApprover() {
        Approval approval = approvalRepository.save(
                new Approval(document, approver));

        entityManager.flush();
        entityManager.clear();

        List<Approval> approvalList =
                approvalRepository.findByApprover(approver);

        assertEquals(1, approvalList.size());
        assertEquals(approval.getApprovalId(),
                approvalList.get(0).getApprovalId());

        assertTrue(approvalRepository.findByApprover(author).isEmpty());
    }

    // 결재자 및 결재 상태별 조회
    @Test
    public void findByApproverAndStatus() {
        approvalRepository.save(new Approval(document, approver));

        entityManager.flush();
        entityManager.clear();

        assertEquals(1, approvalRepository
                .findByApproverAndStatus(approver, "PENDING").size());

        assertTrue(approvalRepository
                .findByApproverAndStatus(approver, "APPROVED").isEmpty());

        assertTrue(approvalRepository
                .findByApproverAndStatus(approver, "REJECTED").isEmpty());

        assertTrue(approvalRepository
                .findByApproverAndStatus(author, "PENDING").isEmpty());
    }

    // 특정 문서의 결재 상태 존재 여부 확인
    @Test
    public void existsByDocumentAndStatus() {
        assertFalse(approvalRepository
                .existsByDocumentAndStatus(document, "PENDING"));

        approvalRepository.save(new Approval(document, approver));

        entityManager.flush();
        entityManager.clear();

        assertTrue(approvalRepository
                .existsByDocumentAndStatus(document, "PENDING"));

        assertFalse(approvalRepository
                .existsByDocumentAndStatus(document, "APPROVED"));
    }


}


