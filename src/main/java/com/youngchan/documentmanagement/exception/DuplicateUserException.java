package com.youngchan.documentmanagement.exception;

public class DuplicateUserException  extends RuntimeException {

    public DuplicateUserException(String message) {
        super(message);
    }

}
//super(message)를 사용하는 이유는 무엇일까?
//부모 클래스인 RuntimeException의 생성자를 호출하여 예외 메시지를 설정하기 위해서
//RuntimeException을 상속하면 어떤 기능을 물려받을까?
//RuntimeException을 상속하면 예외 처리 시 예외 메시지를 설정하고, 예외를 발생시킬 수 있는 기능을 물려받음
//커스텀 예외를 사용하면 기존 RuntimeException보다 어떤 점이 좋아질까?
//커스텀 예외를 사용하면 예외의 의미를 명확하게 전달할 수 있고, 예외 처리 시 특정 예외를 구분하여 처리할 수 있음