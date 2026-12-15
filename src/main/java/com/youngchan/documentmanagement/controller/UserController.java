package com.youngchan.documentmanagement.controller;

import com.youngchan.documentmanagement.dto.ApproverCandidateResponse;
import com.youngchan.documentmanagement.dto.UserRegisterRequest;
import com.youngchan.documentmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity; //HTTP 응답을 구성하는 클래스
import org.springframework.http.HttpStatus; //HTTP 상태 코드를 나타내는 클래스

import java.security.Principal;
import java.util.List;

//@RestController   //REST API Controller 선언  클래스에 선언
//@RequestMapping   //공통 URL 지정              클래스에 선언
//@PostMapping      //POST 요청 처리             메서드에 선언
//@RequestBody      //JSON을 DTO 객체로 변환      매개변수에 선언
//@Valid            //DTO 검증                   매개변수에 선언

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    // 그냥 @PostMapping는  POST /api/users의 주소를 처리하는 메서드임을 나타내는 어노테이션
 /*   @PostMapping("/register")
    public String registerUser(@Valid @RequestBody UserRegisterRequest request)
    {
        userService.registerUser(request.getLoginId(), request.getPassword(), request.getUserName(), request.getEmail());
        return "회원가입이 완료되었습니다.";
    }*/
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@Valid @RequestBody UserRegisterRequest request)
    {
        userService.registerUser(request.getLoginId(), request.getPassword(), request.getUserName(), request.getEmail());
        //ResponseEntity를 사용하면 HTTP 상태 코드, 헤더, 본문을 직접 제어할 수 있음
        //ResponseEntity.status(HttpStatus.CREATED)는 HTTP 상태 코드를 201 Created로 설정
        //ResponseEntity.body("회원가입이 완료되었습니다.")는 응답 본문에 "회원가입이 완료되었습니다."라는 메시지를 포함
        return ResponseEntity.status(HttpStatus.CREATED).body("회원가입이 완료되었습니다.");
    }


    @GetMapping("/approver-candidates")
    public ResponseEntity<List<ApproverCandidateResponse>> getApproverCandidates(
            Principal principal) {

        return ResponseEntity.ok(
                userService.getApproverCandidates(principal.getName())
        );
    }
}


// Controller에서 Repository를 직접 호출하지 않는 이유
//책임을 분리하고 비즈니스 규칙을 일관되게 관리하기 위해서
//기능이 늘어날 수록 Service 계층을 두틑 편이 안전하고 유지보수에 좋음
// @RequestBody와 @Valid의 역할 차이
//@RequestBody는 요청문을 자바 객체로 변환  @Validsms 변환된 객체의 필드에 지정한 검증 규칙을 적용
// 회원가입에 GET이 아닌 POST를 사용하는 이유
//회원가입은 서버의 상태를 변경하는 작업이므로 GET이 아닌 POST를 사용해야함
//HTTP에서 GET은 데이터를 조회하는 용도/ 요청만으로 서버상태가 바뀌지 않아야함
// get으로 가입을 처리하면 자동 요청들 만으로도 가입이 실행될 수 있음
//get 요청의 주소는 기록 공유 될 수 있어 가입 정보를 URL에 넣은것도 부적절함
//보통 가입 정보는 요청 본문에 담아 POST /users 같은 엔드포인트로 보내고, 조회에는 GET을 사용

//ResponseEntity를 사용하면 아래 세 가지 요소를 직접 제어
//    Status Code — 처리 결과201 Created
//    Headers — 응답 부가 정보Content-Type: text/plain
//    Body — 실제 응답 데이터회원가입이 완료되었습니다.

//  ResponseEntity<String>에서 String은 무엇을 의미하는가?
//  템플릿으로<T> 지정된 타입을 의미함. 이 경우, 응답 본문(body)의 데이터 타입을 의미함. 이 경우, 응답 본문은 단순한 문자열 메시지임
//  String은 응답 본문(body)의 데이터 타입을 의미함. 이 경우, 응답 본문은 단순한 문자열 메시지임
//
//  문자열이 아닌 DTO 객체를 응답하려면 어떻게 선언해야 하는가?
//  ResponseEntity<UserResponse>와 같이 제네릭 타입을 DTO 클래스로 지정하면 됨.
//  UserResponse는 응답에 필요한 필드만 포함하는 DTO 클래스임
//
//  HttpStatus.CREATED 대신 숫자 201을 사용하지 않는 이유는 무엇일까?
//  HttpStatus.CREATED는 201 상태 코드를 의미하는 상수임. 숫자 201을 직접 사용하는 것보다 가독성이 좋고,
//  의미를 명확하게 전달할 수 있음. 또한, 오타나 잘못된 상태 코드 사용을 방지할 수 있음