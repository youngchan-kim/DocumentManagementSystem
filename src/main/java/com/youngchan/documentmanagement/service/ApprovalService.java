package com.youngchan.documentmanagement.service;


import com.youngchan.documentmanagement.dto.ApprovalResponse;
import com.youngchan.documentmanagement.entity.Approval;
import com.youngchan.documentmanagement.entity.Document;
import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.exception.InvalidDocumentStatusException;
import com.youngchan.documentmanagement.repository.ApprovalRepository;
import com.youngchan.documentmanagement.repository.DocumentRepository;
import com.youngchan.documentmanagement.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.youngchan.documentmanagement.exception.DocumentNotFoundException;
import com.youngchan.documentmanagement.exception.ApprovalNotFoundException;
import com.youngchan.documentmanagement.exception.UserNotFoundException;

import java.util.List;


//3.서비스 층 만들기(생성자 주입 필요 주입 된다음 바뀔 일이 없으니 final로 만들기)
//결재 처리에 필요한 기능         결재 문서를 확인해야함
//결재 데이터 저장 및 조회        결재 문서를 저장하고 조회 할 수 있는
//결재 대상 문서 조회
//결재 대상 문서 상태 변경
//결재자 정보 조회
@Service
public class ApprovalService {
    private final ApprovalRepository approvalRepository;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    @PersistenceContext
    //Entity의 영속성 관리
    private EntityManager entityManager;


    public ApprovalService(ApprovalRepository approvalRepository, DocumentRepository documentRepository, UserRepository userRepository) {
        this.approvalRepository = approvalRepository;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    //생성        1.결재 요청
    //조회        2.특정 결재 상세 조회
    //조회        3.특정 문서의 결재 내역 조회
    //조회        4.로그인한 결재자의 결재 대기 목록 조회
    //상태변경     5.결재 승인
    //상태변경     6.결재 반려

    //1.결재 요청
    //결재 정보를 저장하고 문서 상태를 PENDING(대기)로 바꾸어 주는 작업을 한번에 커밋함
    @Transactional
    public ApprovalResponse createApproval (Long documentId, Long approverId, String loginId) {

        //대상 문서 조회
        Document document = documentRepository
                .findByIdForUpdate(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(
                        "문서가 존재하지 않습니다."));
        //작성자 권한 확인
        if (!loginId.equals(document.getAuthor().getLoginId())){
            throw new AccessDeniedException("문서의 작성자만 결재를 요청할 수 있습니다.");
        }
        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new UserNotFoundException(
                        "조회된 결재자가 없습니다."));

        validateApprover(document, approver);

        validateDraft(document);
        //결재중인 문서가 있으면 true 반환
        if(approvalRepository.existsByDocumentAndStatus(document, "PENDING"))
        {
            throw new InvalidDocumentStatusException("결재중인 문서가 있습니다.");
        }
        document.changeStatus("PENDING");

        Approval approval = approvalRepository.save(
                new Approval(document, approver)
        );

        entityManager.flush();
        entityManager.refresh(approval);

        return new ApprovalResponse(approval);
    }

//2.특정 결재 상세 조회
    //결재 고유번호를 이용해 결재 정보를 조회한다.
    // 단, 해당 문서의 작성자 또는 지정된 결재자만 조회할 수 있다.
    @Transactional(readOnly = true)
    public ApprovalResponse getApproval(Long approvalId, String loginId) {
        Approval approval = approvalRepository.findById(approvalId)
                .orElseThrow(()-> new ApprovalNotFoundException("없는 결재 문서의 번호입니다."));
        if(!approval.getApprover().getLoginId().equals(loginId)&&!approval.getDocument().getAuthor().getLoginId().equals(loginId))
        {
            throw new AccessDeniedException("조회 권한이 없습니다.");
        }
        return new ApprovalResponse(approval);
    }

    //3.특정 문서의 결재 내역 조회
    //문서 고유번호를 통해 대상 문서를 조회
    //문서가 존재하지 않으면 예외를 발생
    //해당 문서의 작성자만 전체 결재 내역을 조회
    //결재 내역이 없으면 빈 List를 반환
    //데이터를 변경하지 않는 조회 전용 기능
    @Transactional(readOnly = true)
    public List<ApprovalResponse> getDocumentApprovals(Long documentId, String loginId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException("문서가 존재하지 않습니다."));
        if (!loginId.equals(document.getAuthor().getLoginId())) {
            throw new AccessDeniedException("조회 권한이 없습니다.");
        }
        return approvalRepository.findByDocument(document).stream().map(ApprovalResponse::new).toList();
    }

    //4.로그인한 결재자의 결재 대기 목록 조회
    //로그인한 사용자가 자신에게 요청된 결재 중 아직 처리하지 않은 결재 목록을 조회하는 기능
    //로그인한 사용자의 정보를 조회
    //사용자가 존재하지 않으면 예외를 발생
    //자신이 결재자로 지정된 결재만 조회
    //결재 상태가 PENDING인 데이터만 조회
    //결재 대기 목록이 없으면 빈 List를 반환
    //데이터를 변경하지 않는 조회 전용 기능
    @Transactional(readOnly = true)
    public List<ApprovalResponse> getPendingApprovals(String loginId){
       User user = userRepository.findByLoginId(loginId)
               .orElseThrow(()-> new UserNotFoundException("사용자가 존재하지 않습니다."));
       return approvalRepository.findByApproverAndStatus(user, "PENDING").stream().map(ApprovalResponse::new).toList();
    }

    //5.결재 승인
    //지정된 결재자가 자신에게 요청된 문서를 승인하는 기능
    //결재 고유번호를 통해 결재 정보를 조회
    //결재 정보가 존재하지 않으면 예외를 발생
    //지정된 결재자만 승인
    //Approval과 Document 모두 PENDING 상태
    //Approval의 상태를 APPROVED로 변경
    //Document의 상태를 APPROVED로 변경
    //결재 의견을 저장한다. 승인 의견은 생략
    //모든 변경 작업은 하나의 트랜잭션으로 처리
    @Transactional
    public ApprovalResponse approve(Long approvalId, String loginId, String commentText)
    {
        Approval approval = findPendingApproval(approvalId, loginId);

        // 승인 의견은 선택 사항이지만 최대 1000자로 제한한다.
        if (commentText != null && commentText.length() > 1000) {
            throw new IllegalArgumentException("승인 의견은 1000자를 초과할 수 없습니다.");
        }

        approval.changeCommentText(commentText);
        approval.changeStatus("APPROVED");
        approval.getDocument().changeStatus("APPROVED");

        entityManager.flush();
        entityManager.refresh(approval);
        return new ApprovalResponse(approval);
    }

    //6.결재 반려
    //지정된 결재자가 자신에게 요청된 문서를 반려하는 기능
    //결재 정보가 존재
    //지정된 결재자만 반려
    //Approval과 Document 모두 PENDING 상태
    //Approval의 상태를 REJECTED로 변경
    //Document의 상태를 REJECTED로 변경
    //반려 사유를 저장
    //모든 변경 작업은 하나의 트랜잭션으로 처리
    @Transactional
    public ApprovalResponse reject(Long approvalId, String loginId, String commentText)
    {
        Approval approval = findPendingApproval(approvalId, loginId);

        // 반려 사유는 필수이며 최대 1000자로 제한한다.
        if (commentText == null || commentText.isBlank() || commentText.length() > 1000) {
            throw new IllegalArgumentException("반려 사유는 필수이며 1000자를 초과할 수 없습니다.");
        }

        approval.changeCommentText(commentText);
        approval.changeStatus("REJECTED");
        approval.getDocument().changeStatus("REJECTED");

        entityManager.flush();
        entityManager.refresh(approval);
        return new ApprovalResponse(approval);
    }

    private Approval findPendingApproval(Long approvalId, String loginId) {

        Approval approval = approvalRepository
                .findByIdForUpdate(approvalId)
                .orElseThrow(() -> new ApprovalNotFoundException(
                        "결재 정보가 존재하지 않습니다."));

        // 지정된 결재자만 승인 또는 반려할 수 있다.
        if (!approval.getApprover().getLoginId().equals(loginId)) {
            throw new AccessDeniedException("지정된 결재자가 아닙니다.");
        }

        // 결재와 문서 모두 PENDING 상태에서만 처리할 수 있다.
        if (!"PENDING".equals(approval.getStatus())
                || !"PENDING".equals(approval.getDocument().getStatus())) {
            throw new InvalidDocumentStatusException("결재 대기 상태가 아닙니다.");
        }

        return approval;
    }

    private void validateDraft(Document document)
    {
        if(!"DRAFT".equals(document.getStatus()))  {
            throw new InvalidDocumentStatusException("작성 중인 문서만 결재 요청 할 수 있습니다.");
        }
    }

    private void validateApprover(Document document, User approver) {

        if (document.getAuthor().getUserId()
                .equals(approver.getUserId())) {
            throw new IllegalArgumentException(
                    "본인을 결재자로 지정할 수 없습니다.");
        }

        if (!"ACTIVE".equals(approver.getStatus())) {
            throw new IllegalArgumentException(
                    "비활성 사용자는 결재자로 지정할 수 없습니다.");
        }
    }
}
