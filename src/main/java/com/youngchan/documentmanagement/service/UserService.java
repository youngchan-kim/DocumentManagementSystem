package com.youngchan.documentmanagement.service;

import com.youngchan.documentmanagement.dto.ApproverCandidateResponse;
import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.exception.DuplicateUserException;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.youngchan.documentmanagement.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

//UserService는 사용자 관련 업무 규칙을 처리하는 서비스 계층 클래스
//서비스 빈(bean)으로 등록한것 등록 하게 되면 관리까지 할 수 있게 됨
//서비스 계층은 비즈니스 로직을 처리하는 계층으로, 컨트롤러와 리포지토리 사이에서 데이터를 처리하고 비즈니스 규칙을 적용하는 역할을 수행
//@Service를 붙이면 Spring이 객체를 생성하고 애플리케이션 종료까지 생명주기를 관리
//기본 범위는 싱글턴이라 보통 객체 하나를 여러 요청이 함께 사용
@Service
public class UserService {
    //UserService에서 UserRepository를 사용하려면 Repository 객체가 필요할 텐데, 우리가 직접 new UserRepository()로 객체를 생성할 수 있을까?
    //UserService에서는 직접 new UserRepository()로 객체를 생성할 수 없음. 왜냐하면 UserRepository는 인터페이스이기 때문임.
    //UserRepository는 Spring Data JPA에서 제공하는 JpaRepository를 상속받아 구현된 인터페이스임으로, Spring이 런타임 시점에 UserRepository 인터페이스를 구현한 객체를 생성하여 주입해줌
    //다른 곳에서는 사용하지 못하게 private으로 선언한 뒤 생성자를 통해 UserRepository를 주입받음.
    //생성자를 통해 객체 주입 (DI)
    //final로 선언하면 생성자에서 초기화하지 않으면 컴파일 에러가 발생함으로, 생성자를 통해 UserRepository를 주입받음.
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    //BCrypt를 사용하는 이유는 비밀번호를 복호화 가능한 암호문이 아니라 검증 가능한 해시값으로 안전하게 저장
    //비밀번호를 검증하는 메서드 구현
    //기존 UserRepository와 PasswordEncoder를 하나의 생성자에서 동시에 주입가능?
    //가능함. 생성자에서 여러 개의 의존성을 주입받을 수 있음.
    public UserService (UserRepository userRepository, PasswordEncoder passwordEncoder)
    {
        this.userRepository = userRepository;

        this.passwordEncoder = passwordEncoder;
    }

    //회원가입중 이메일과 로그인아이디의 중복확인 및 예외처리는 예외처리로 하기때문에 리턴 값이 필요없음으로 void로 선언
    public void registerUser(String loginId, String password, String userName, String email)
    {
        //회원가입시 로그인아이디와 이메일 중복 확인및 중복 발생시 예외 처리
        if(userRepository.existsByLoginId(loginId)||userRepository.existsByEmail(email))
        {
            //회원가입 중복처럼 처리 방법을 전역 예외 처리기로 모을 상황이라면 다음처럼 커스텀 예외를 RuntimeException으로 만드는 방식
            throw new DuplicateUserException("이미 존재하는 로그인 아이디 또는 이메일입니다.");
        }
        //UserService에 비밀번호 해싱 적용
        //비밀번호를 해시화하여 안전하게 저장
        String hashedPassword = passwordEncoder.encode(password);
        //User 엔티티 생성 및 데이터베이스에 저장
        User user = new User(loginId, hashedPassword, userName, email);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<ApproverCandidateResponse> getApproverCandidates(
            String loginId) {

        return userRepository.findApproverCandidates(loginId);
    }
}


