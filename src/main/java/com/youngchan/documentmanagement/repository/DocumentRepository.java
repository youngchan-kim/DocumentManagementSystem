package com.youngchan.documentmanagement.repository;

import com.youngchan.documentmanagement.entity.Document;
import com.youngchan.documentmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    //특정 작성자의 문서 목록
    List<Document> findByAuthor(User author);
    //특정 상태의 문서 목록
    List<Document> findByStatus(String status);
    //특정 작성자의 특정 상태 문서 목록
    //SELECT * FROM Document WHERE author = ? AND status = ?; 와 개념적으로 같다.
    List<Document> findByAuthorAndStatus(User author, String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Document d WHERE d.documentId = :documentId")
    Optional<Document> findByIdForUpdate(
            @Param("documentId") Long documentId);
}
// findByAuthorAndStatus()에서 And는 어떤 역할을 하는가?
//여러 조건을 연결 하는 역할
// findByAuthor()의 매개변수가 Long이 아닌 User인 이유는 무엇인가?
// entity클래스인 Document 인터페이스에서 User의 정보를 가지고 findByAuthor를 검색하기 때문
//