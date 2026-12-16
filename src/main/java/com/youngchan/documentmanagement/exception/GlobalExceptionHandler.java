package com.youngchan.documentmanagement.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.dao.PessimisticLockingFailureException;


@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<String> handleDuplicateUser(DuplicateUserException e) {
        //HttpStatus.CONFLICT HTTP 409상태코드
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @ExceptionHandler(InvalidDocumentStatusException.class)
    public ResponseEntity<String> handleInvalidDocumentStatusException(InvalidDocumentStatusException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
    }

    @ExceptionHandler(DocumentNotFoundException.class)
    public ResponseEntity<String> handleDocumentNotFoundException(DocumentNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(ApprovalNotFoundException.class)
    public ResponseEntity<String> handleApprovalNotFoundException(ApprovalNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<String> handleUserNotFoundException(UserNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<String> handleLockFailure(
            PessimisticLockingFailureException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("다른 요청이 처리 중입니다. 잠시 후 다시 시도해주세요.");
    }
}
//Controller마다 try-catch를 작성하는 것보다 전역 예외 처리기를 사용하는 것이 좋은 이유는?
//전역 예외 처리기를 사용하면 여러번의 try-catch를 쓰는거 보다 관리하기 편해서
//@ExceptionHandler에 예외 클래스를 지정하는 이유는?
/*
@ExceptionHandler어노테이션의 장점은  사용하면 HttpServletRequest나 WebRequest 등을 얻을 수 있으며 반환 타입으로는 ResponseEntity, String, void 등 자유롭게 활용
- 단점은 특정 컨트롤러에서만 발생하는 예외만 처리 특정 Controller에서만 발생하는 예외만 처리하기 때문에 여러
Controller에서 발생하는 에러 처리 코드가 중복될 수 있으며
- 사용자의 요청과 응답을 처리하는 Controller의 기능에 예외 처리 코드가 섞이며 단일 책임 원칙이 위배됨
*/

//e.getMessage()의 메시지는 어디에서 설정된 것?
// Service에서 예외를 생성할 때 전달한 메시지를
// 부모 클래스의 getMessage()를 통해 가져온다.
