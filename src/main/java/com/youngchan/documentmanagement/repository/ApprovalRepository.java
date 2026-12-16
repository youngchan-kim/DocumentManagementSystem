package com.youngchan.documentmanagement.repository;

import com.youngchan.documentmanagement.entity.Approval;
import com.youngchan.documentmanagement.entity.Document;
import com.youngchan.documentmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

//2.인터페이스만들기
//DocumentRepository를 참고해서 다음 기능을 구현
//기본 CRUD                                    jpaRepository 상속
//특정 문서의 결재 내역 조회                       List
//특정 결재자의 결재 내역 조회                     List
//특정 결재자의 상태별 결재 내역 조회               List
//특정 문서에 특정 상태의 결재가 존재하는지 확인      boolean
public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    //문서의 결재 내역 조회
    List<Approval> findByDocument(Document document);

    //결재자의 결재내역 조회
    List<Approval> findByApprover(User approver);

    //문서 결재자의 상태별 결재 내역 조회
    List<Approval> findByApproverAndStatus(User approver, String status);

    //문서에 특정 상태의 결재가 존재하는지 확인
    boolean existsByDocumentAndStatus(Document document, String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Approval a WHERE a.approvalId = :approvalId")
    Optional<Approval> findByIdForUpdate(
            @Param("approvalId") Long approvalId);
}
