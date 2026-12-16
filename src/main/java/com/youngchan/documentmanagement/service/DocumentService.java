package com.youngchan.documentmanagement.service;

import com.youngchan.documentmanagement.entity.Document;
import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.exception.DocumentNotFoundException;
import com.youngchan.documentmanagement.exception.InvalidDocumentStatusException;
import com.youngchan.documentmanagement.repository.DocumentRepository;
import com.youngchan.documentmanagement.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.youngchan.documentmanagement.dto.DocumentResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import com.youngchan.documentmanagement.exception.UserNotFoundException;


@Service
public class DocumentService {
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    //EntityManager 주입
    @PersistenceContext
    //Entity의 영속성 관리
    private EntityManager entityManager;


    //의존성 주입
    public DocumentService(DocumentRepository documentRepository, UserRepository userRepository){
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public DocumentResponse createDocument(String loginId, String title, String content) {
        // 작성자 조회
        // orElseThrow 조회결과의 존재 여부까지 체크
        User author = userRepository.findByLoginId(loginId).orElseThrow(
                () -> new UserNotFoundException("사용자가 존재하지 않습니다."));

        Document document = documentRepository.saveAndFlush(new Document(author, title, content));
        // DB에서 생성한 시간 값을 응답에 포함하도록 다시 읽는다.
        entityManager.refresh(document);

        //문서 저장과 반환(객체 생성 )
        return new DocumentResponse(document);
    }//문서 생성

    @Transactional(readOnly = true)
    public DocumentResponse  getDocument(Long documentId, String loginId)
    {
        //역할의 분리를 위해 FindOwnedDocument메서드의 내용을 getDocument에 바로 적지 않음
        // 내부 Entity 조회 및 권한 검증과 외부 DTO 반환의 역할을 분리
        // 조회 메서드의 반환형이 변경되어도 수정·삭제 로직에 영향을 주지 않기위해서이다..
        return new DocumentResponse(findOwnedDocument(documentId, loginId));
    }//특정 문서 조회

    //특정 작성자가 작성한 모든 문서를 조회하는 기능
    @Transactional(readOnly = true)
    public List<DocumentResponse> getMyDocuments(String loginId){
        User author = userRepository.findByLoginId(loginId).orElseThrow(
        ()-> new UserNotFoundException("사용자가 존재하지 않습니다."));

        return documentRepository.findByAuthor(author)
                .stream()
                .map(DocumentResponse::new)
                .toList();
    }//자신의 문서 목록 조회

    @Transactional
    public DocumentResponse updateDocument(Long documentId, String loginId, String title, String content)  {
        Document document =
                findOwnedDocumentForUpdate(documentId, loginId);
        validateDraft(document);
         document.changeTitle(title);
        document.changeContent(content);

        entityManager.flush();
        entityManager.refresh(document);
        return new DocumentResponse(document) ;
    }//문서 수정


    //documentId를 이용해 기존 문서 조회.
    //문서가 존재하지 않으면 예외 발생.
    //Document의 changeTitle() 호출.
    //Document의 changeContent() 호출.
    //수정된 Document 객체 반환.

    // @Transactional 적용 시
    // 1. 트랜잭션 시작
    // 2. Entity 조회 및 영속성 컨텍스트에서 관리
    // 3. Entity의 필드값 변경
    // 4. Dirty Checking으로 변경 사항 감지
    // 5. Flush를 통해 UPDATE SQL 실행
    // 6. 정상 종료 시 Commit
    @Transactional
    public void deleteDocument(Long documentId, String loginId)
    {
        Document document =
                findOwnedDocumentForUpdate(documentId, loginId);
        validateDraft(document);
        documentRepository.delete(document);

    }//문서 삭제
    //documentId를 이용해 기존 문서 조회
    //문서가 존재하지 않으면 예외 발생
    //DocumentRepository를 이용해 문서 삭제

    private Document findOwnedDocument(Long documentId, String loginId)
    {
        Document document = documentRepository.findById(documentId).orElseThrow(
                ()->new DocumentNotFoundException("문서가 존재하지 않습니다."));

        if(!loginId.equals(document.getAuthor().getLoginId())){
            throw new AccessDeniedException("문서에 접근할 권한이 없습니다.");
        }
        return document;
    }

    private void validateDraft(Document document)
    {
        if(!"DRAFT".equals(document.getStatus()))  {
            throw new InvalidDocumentStatusException("작성 중인 문서만 수정하거나 삭제할 수 있습니다.");
        }
    }
    private Document findOwnedDocumentForUpdate(
            Long documentId, String loginId) {

        Document document = documentRepository
                .findByIdForUpdate(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(
                        "문서가 존재하지 않습니다."));

        if (!loginId.equals(document.getAuthor().getLoginId())) {

            throw new AccessDeniedException(
                    "문서에 접근할 권한이 없습니다.");
        }

        return document;
    }
}
// Entity와 외부 응답 데이터의 역할을 분리하기 위해 DTO를 반환한다.
// 트랜잭션 내부에서 DTO로 변환하여 Lazy Loading 오류를 방지한다.
// Entity 내부 정보의 노출을 방지하고 API와 DB 구조의 의존성을 줄인다.
