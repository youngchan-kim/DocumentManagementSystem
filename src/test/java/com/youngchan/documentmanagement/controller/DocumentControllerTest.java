package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.dto.DocumentResponse;
import com.youngchan.documentmanagement.repository.DocumentRepository;
import com.youngchan.documentmanagement.service.DocumentService;
import com.youngchan.documentmanagement.service.UserService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach ;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private DocumentRepository documentRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String AUTHOR = "docTest01";
    private static final String OTHER_USER = "docTest02";
    private static final String URL = "/api/documents";

    @BeforeEach
    void setUp() {
        userService.registerUser(
                AUTHOR, "test1234",
                "작성자", "doctest01@example.com");

        userService.registerUser(
                OTHER_USER, "test1234",
                "다른 사용자", "doctest02@example.com");

        entityManager.flush();
        entityManager.clear();
    }

    // 테스트용 문서 생성
    private Long createTestDocument() {
        DocumentResponse response =
                documentService.createDocument(
                        AUTHOR, "테스트 문서", "테스트 내용");

        return response.getDocumentId();
    }

    // 테스트용 문서 상태 변경
    private void changeStatus(Long documentId, String status) {
        entityManager.flush();

        entityManager.createNativeQuery(
                        "UPDATE DOCUMENTS SET STATUS = :status " +
                                "WHERE DOCUMENT_ID = :documentId")
                .setParameter("status", status)
                .setParameter("documentId", documentId)
                .executeUpdate();

        entityManager.clear();
    }

    // 1. 문서 생성
    @Test
    void createDocument() throws Exception {
        mockMvc.perform(post(URL)
                        .with(user(AUTHOR))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "새 문서",
                                    "content": "새 문서 내용"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.documentId").isNumber())
                .andExpect(jsonPath("$.title").value("새 문서"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.authorName").value("작성자"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        entityManager.flush();
        entityManager.clear();

        assertEquals(1,
                documentService.getMyDocuments(AUTHOR).size());
    }

    // 2. 자신의 문서 조회
    @Test
    void getDocument() throws Exception {
        Long documentId = createTestDocument();

        mockMvc.perform(get(URL + "/" + documentId)
                        .with(user(AUTHOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentId").value(documentId))
                .andExpect(jsonPath("$.title").value("테스트 문서"));
    }

    // 3. 자신의 문서 목록 조회
    @Test
    void getMyDocuments() throws Exception {
        createTestDocument();
        createTestDocument();

        documentService.createDocument(
                OTHER_USER, "다른 문서", "다른 내용");

        mockMvc.perform(get(URL)
                        .with(user(AUTHOR)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].authorName").value("작성자"))
                .andExpect(jsonPath("$[1].authorName").value("작성자"));
    }

    // 4. 자신의 문서 수정
    @Test
    void updateDocument() throws Exception {
        Long documentId = createTestDocument();

        mockMvc.perform(put(URL + "/" + documentId)
                        .with(user(AUTHOR))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "수정된 제목",
                                    "content": "수정된 내용"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("수정된 제목"))
                .andExpect(jsonPath("$.content").value("수정된 내용"))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        entityManager.flush();
        entityManager.clear();

        assertEquals("수정된 제목",
                documentRepository.findById(documentId)
                        .orElseThrow().getTitle());
    }

    // 5. 자신의 문서 삭제
    @Test
    void deleteDocument() throws Exception {
        Long documentId = createTestDocument();

        mockMvc.perform(delete(URL + "/" + documentId)
                        .with(user(AUTHOR))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        entityManager.flush();
        entityManager.clear();

        assertFalse(documentRepository.existsById(documentId));
    }

    // 6. 다른 작성자의 문서 조회
    @Test
    void getOtherDocument() throws Exception {
        Long documentId = createTestDocument();

        mockMvc.perform(get(URL + "/" + documentId)
                        .with(user(OTHER_USER)))
                .andExpect(status().isForbidden());
    }

    // 7. 다른 작성자의 문서 수정
    @Test
    void updateOtherDocument() throws Exception {
        Long documentId = createTestDocument();

        mockMvc.perform(put(URL + "/" + documentId)
                        .with(user(OTHER_USER))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "권한 없는 수정",
                                    "content": "수정 내용"
                                }
                                """))
                .andExpect(status().isForbidden());

        assertEquals("테스트 문서",
                documentRepository.findById(documentId)
                        .orElseThrow().getTitle());
    }

    // 8. 다른 작성자의 문서 삭제
    @Test
    void deleteOtherDocument() throws Exception {
        Long documentId = createTestDocument();

        mockMvc.perform(delete(URL + "/" + documentId)
                        .with(user(OTHER_USER))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        assertTrue(documentRepository.existsById(documentId));
    }

    // 9. 존재하지 않는 문서 조회
    @Test
    void getNotFoundDocument() throws Exception {
        mockMvc.perform(get(URL + "/-1")
                        .with(user(AUTHOR)))
                .andExpect(status().isNotFound());
    }

    // 10. 결재 대기 문서 수정
    @Test
    void updatePendingDocument() throws Exception {
        Long documentId = createTestDocument();
        changeStatus(documentId, "PENDING");

        mockMvc.perform(put(URL + "/" + documentId)
                        .with(user(AUTHOR))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "수정 시도",
                                    "content": "수정 내용"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    // 11. 결재 대기 문서 삭제
    @Test
    void deletePendingDocument() throws Exception {
        Long documentId = createTestDocument();
        changeStatus(documentId, "PENDING");

        mockMvc.perform(delete(URL + "/" + documentId)
                        .with(user(AUTHOR))
                        .with(csrf()))
                .andExpect(status().isConflict());
    }

    // 12. 결재 완료 문서 수정
    @Test
    void updateApprovedDocument() throws Exception {
        Long documentId = createTestDocument();
        changeStatus(documentId, "APPROVED");

        mockMvc.perform(put(URL + "/" + documentId)
                        .with(user(AUTHOR))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "수정 시도",
                                    "content": "수정 내용"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    // 13. 결재 완료 문서 삭제
    @Test
    void deleteApprovedDocument() throws Exception {
        Long documentId = createTestDocument();
        changeStatus(documentId, "APPROVED");

        mockMvc.perform(delete(URL + "/" + documentId)
                        .with(user(AUTHOR))
                        .with(csrf()))
                .andExpect(status().isConflict());
    }

    // 14. 빈 제목 검증
    @Test
    void createDocumentWithEmptyTitle() throws Exception {
        mockMvc.perform(post(URL)
                        .with(user(AUTHOR))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "content": "문서 내용"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    // 15. 제목 최대 길이 검증
    @Test
    void createDocumentWithLongTitle() throws Exception {
        String title = "A".repeat(201);

        mockMvc.perform(post(URL)
                        .with(user(AUTHOR))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "%s",
                                    "content": "문서 내용"
                                }
                                """.formatted(title)))
                .andExpect(status().isBadRequest());
    }

    // 16. 로그인하지 않은 사용자
    @Test
    void accessWithoutLogin() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().is3xxRedirection());
    }

    // 17. CSRF 토큰 없이 문서 생성
    @Test
    void createDocumentWithoutCsrf() throws Exception {
        mockMvc.perform(post(URL)
                        .with(user(AUTHOR))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "테스트",
                                    "content": "테스트 내용"
                                }
                                """))
                .andExpect(status().isForbidden());
    }
}