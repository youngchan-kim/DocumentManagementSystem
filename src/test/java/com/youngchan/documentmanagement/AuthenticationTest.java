package com.youngchan.documentmanagement;

import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.repository.UserRepository;
import com.youngchan.documentmanagement.service.UserService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String LOGIN_ID = "authTest01";
    private static final String PASSWORD = "test1234";
    private static final String EMAIL = "authtest01@example.com";

    // 공통 테스트 계정 생성
    private void createTestUser() {
        userService.registerUser(
                LOGIN_ID,
                PASSWORD,
                "Test User",
                EMAIL
        );

        entityManager.flush();
        entityManager.clear();
    }

    // 공통 로그인 및 세션 반환
    private MockHttpSession loginAndGetSession() throws Exception {

        MvcResult result = mockMvc.perform(formLogin()
                        .user(LOGIN_ID)
                        .password(PASSWORD))
                .andExpect(authenticated()
                        .withUsername(LOGIN_ID))
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result.getRequest().getSession(false);

        assertNotNull(session);

        return session;
    }

    // 1. 정상 로그인
    @Test
    void testLoginSuccess() throws Exception {

        createTestUser();

        mockMvc.perform(formLogin()
                        .user(LOGIN_ID)
                        .password(PASSWORD))
                .andExpect(authenticated()
                        .withUsername(LOGIN_ID));
    }

    // 2. 잘못된 비밀번호
    @Test
    void testInvalidPassword() throws Exception {

        createTestUser();

        mockMvc.perform(formLogin()
                        .user(LOGIN_ID)
                        .password("wrongPassword"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    // 3. 존재하지 않는 사용자
    @Test
    void testUserNotFound() throws Exception {

        mockMvc.perform(formLogin()
                        .user("nonExistingAuthTestUser")
                        .password(PASSWORD))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    // 4. 비활성화 계정 로그인 차단
    @Test
    void testInactiveUser() throws Exception {

        createTestUser();

        User user = userRepository.findByLoginId(LOGIN_ID)
                .orElseThrow();

        user.deactivate();

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(formLogin()
                        .user(LOGIN_ID)
                        .password(PASSWORD))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    // 5. 비로그인 사용자 접근 제한
    @Test
    void testUnauthenticatedAccess() throws Exception {

        mockMvc.perform(get("/test"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(unauthenticated());
    }

    // 6. 세션을 통한 인증 유지
    @Test
    void testSessionAuthentication() throws Exception {

        createTestUser();

        MockHttpSession session = loginAndGetSession();

        mockMvc.perform(get("/test")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(authenticated()
                        .withUsername(LOGIN_ID))
                .andExpect(content()
                        .string("Spring Boot Server OK"));
    }

    // 7. 로그아웃 및 인증 해제
    @Test
    void testLogout() throws Exception {

        createTestUser();

        MockHttpSession session = loginAndGetSession();

        mockMvc.perform(post("/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());

        // 기존 세션 무효화 확인
        assertTrue(session.isInvalid());

        // 인증 없이 보호된 페이지 재접근
        mockMvc.perform(get("/test"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(unauthenticated());
    }

    // 8. CSRF 토큰 없는 POST 요청 차단
    @Test
    void testCsrfProtection() throws Exception {

        String json = """
                {
                    "loginId": "csrfTest01",
                    "password": "test1234",
                    "userName": "CSRF Test User",
                    "email": "csrftest01@example.com"
                }
                """;

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());

        // 실제 회원가입이 이루어지지 않았는지 확인
        assertFalse(userRepository.existsByLoginId("csrfTest01"));
    }
}
