package com.youngchan.documentmanagement.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // 1. 정상 회원가입 테스트
    @Test
    void testRegisterUser() throws Exception {

        String json = """
                {
                    "loginId": "controllertest01",
                    "password": "test1234",
                    "userName": "Test User",
                    "email": "controllertest01@example.com"
                }
                """;

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "회원가입이 완료되었습니다."));
    }

    // 2. 아이디 중복 테스트
    @Test
    void testDuplicateLoginId() throws Exception {

        String firstUser = """
                {
                    "loginId": "duplicate01",
                    "password": "test1234",
                    "userName": "First User",
                    "email": "first@example.com"
                }
                """;

        String secondUser = """
                {
                    "loginId": "duplicate01",
                    "password": "test1234",
                    "userName": "Second User",
                    "email": "second@example.com"
                }
                """;

        // 첫 번째 회원가입
        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstUser))
                .andExpect(status().isCreated());

        // 동일한 아이디로 회원가입
        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondUser))
                .andExpect(status().isConflict())
                .andExpect(content().string(
                        "이미 존재하는 로그인 아이디 또는 이메일입니다."));
    }

    // 3. 이메일 중복 테스트
    @Test
    void testDuplicateEmail() throws Exception {

        String firstUser = """
                {
                    "loginId": "emailtest01",
                    "password": "test1234",
                    "userName": "First User",
                    "email": "duplicate@example.com"
                }
                """;

        String secondUser = """
                {
                    "loginId": "emailtest02",
                    "password": "test1234",
                    "userName": "Second User",
                    "email": "duplicate@example.com"
                }
                """;

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstUser))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondUser))
                .andExpect(status().isConflict());
    }

    // 4. 아이디 미입력 테스트
    @Test
    void testEmptyLoginId() throws Exception {

        String json = """
                {
                    "loginId": "",
                    "password": "test1234",
                    "userName": "Test User",
                    "email": "emptyid@example.com"
                }
                """;

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    // 5. 비밀번호 길이 검증 테스트
    @Test
    void testInvalidPassword() throws Exception {

        String json = """
                {
                    "loginId": "passwordtest01",
                    "password": "1234",
                    "userName": "Test User",
                    "email": "passwordtest@example.com"
                }
                """;

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    // 6. 이메일 형식 검증 테스트
    @Test
    void testInvalidEmail() throws Exception {

        String json = """
                {
                    "loginId": "invalidemail01",
                    "password": "test1234",
                    "userName": "Test User",
                    "email": "invalid-email"
                }
                """;

        mockMvc.perform(post("/api/users/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}