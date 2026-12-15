package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.exception.DuplicateUserException;
import com.youngchan.documentmanagement.service.UserService;
import com.youngchan.documentmanagement.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import com.youngchan.documentmanagement.dto.ApproverCandidateResponse;
import org.junit.jupiter.api.DisplayName;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

@SpringBootTest
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    public void testRegisterUser() {

        // Given : 데이터 준비
        String loginId = "testuser";
        String password = "testpassword";
        String userName = "Test User";
        String email = "first@example.com";

        // When : 회원가입 실행
        userService.registerUser(
                loginId, password, userName, email
        );

        // Then : 저장된 사용자 조회
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow();

        // 입력한 정보와 저장된 정보 비교
        assertEquals(loginId, user.getLoginId());
        assertEquals(userName, user.getUserName());
        assertEquals(email, user.getEmail());

        // 비밀번호가 원문 그대로 저장되지 않았는지 확인
        assertNotEquals(password, user.getPasswordHash());
    }

    @Test
    public void testDuplicateLoginId() {
        // Given : 데이터 준비
        // Given : 데이터 준비
        String loginId1 = "testuser";
        String password1 = "testpassword";
        String userName1 = "Test User";
        String email1 = "first@example.com";


        String loginId2 = "testuser";
        String password2 = "testpassword";
        String userName2 = "Test User";
        String email2 = "second@example.com";

        // When : 첫 번째 회원가입 실행
        userService.registerUser(loginId1, password1, userName1, email1);
        User user = userRepository.findByLoginId(loginId1)
                .orElseThrow();
        // 입력한 정보와 저장된 정보 비교
        assertEquals(loginId1, user.getLoginId());
        assertEquals(userName1, user.getUserName());
        assertEquals(email1, user.getEmail());

        // Then : 두 번째 회원가입 시도에서 예외 발생 확인
        assertThrows(DuplicateUserException.class, () -> {
            userService.registerUser(loginId2, password2, userName2, email2);
        });
    }

    @Test
    public void testDuplicateEmail() {
        // Given : 데이터 준비
        String loginId1 = "testuser1";
        String password1 = "testpassword";
        String userName1 = "Test User";
        String email1 = "first@example.com";

        String loginId2 = "testuser2";
        String password2 = "testpassword";
        String userName2 = "Test User";
        String email2 = "first@example.com"; // 동일한 이메일

        // When : 첫 번째 회원가입 실행
        userService.registerUser(loginId1, password1, userName1, email1);
        User user = userRepository.findByLoginId(loginId1)
                .orElseThrow();
        // 입력한 정보와 저장된 정보 비교
        assertEquals(loginId1, user.getLoginId());
        assertEquals(userName1, user.getUserName());
        assertEquals(email1, user.getEmail());

        // Then : 두 번째 회원가입 시도에서 예외 발생 확인
        assertThrows(DuplicateUserException.class, () -> {
            userService.registerUser(loginId2, password2, userName2, email2);
        });
    }
    @Test
    @DisplayName("활성 사용자를 결재자 후보로 조회")
    void activeApproverCandidateTest() {

        userService.registerUser(
                "candidateAuthor", "test1234",
                "작성자", "candidateAuthor@example.com");

        userService.registerUser(
                "candidateActive", "test1234",
                "결재자", "candidateActive@example.com");

        entityManager.flush();
        entityManager.clear();

        List<ApproverCandidateResponse> candidates =
                userService.getApproverCandidates("candidateAuthor");

        assertTrue(candidates.stream().anyMatch(
                candidate -> "candidateActive".equals(
                        candidate.getLoginId())
        ));
    }

    @Test
    @DisplayName("본인은 결재자 후보에서 제외")
    void excludeSelfFromCandidatesTest() {

        userService.registerUser(
                "candidateSelf", "test1234",
                "작성자", "candidateSelf@example.com");

        entityManager.flush();
        entityManager.clear();

        List<ApproverCandidateResponse> candidates =
                userService.getApproverCandidates("candidateSelf");

        assertFalse(candidates.stream().anyMatch(
                candidate -> "candidateSelf".equals(
                        candidate.getLoginId())
        ));
    }

    @Test
    @DisplayName("비활성 사용자는 결재자 후보에서 제외")
    void excludeInactiveCandidateTest() {

        userService.registerUser(
                "candidateAuthor", "test1234",
                "작성자", "candidateAuthor@example.com");

        userService.registerUser(
                "candidateInactive", "test1234",
                "비활성 사용자", "candidateInactive@example.com");

        User inactiveUser = userRepository
                .findByLoginId("candidateInactive")
                .orElseThrow();

        inactiveUser.deactivate();

        entityManager.flush();
        entityManager.clear();

        List<ApproverCandidateResponse> candidates =
                userService.getApproverCandidates("candidateAuthor");

        assertFalse(candidates.stream().anyMatch(
                candidate -> "candidateInactive".equals(
                        candidate.getLoginId())
        ));
    }
}