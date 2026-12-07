package com.youngchan.documentmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO에 passwordHash가 아닌 password를 사용하는 이유는 무엇일까?
// Hash된 비밀번호를 클라이언트에 줄 필요가 없어서
// DTO는 응답이 아닌 요청을 처리하기 위한 객체이므로 클라이언트가 입력한 비밀번호를 그대로 받아서 서비스 계층에서 해싱하여 저장하는 것이 안전함
// DTO에 userId가 필요하지 않은 이유는 무엇일까?
//userID는 데이터베이스에서 자동이로 생성 됨으로 전달 할 필요가 없음
// DTO와 Entity를 분리하면 어떤 장점이 있을까
// Entity는 데이터베이스와 직접 매핑 되지만 dto는 데이터베이스와 직접 매핑 되지 않고 중간에서 전달함으로 필요한 정보만 전달할 수 있어서 정확하고 가벼운 데이터를 전달할 수 있음
public class UserRegisterRequest {
    @NotBlank(message = "아이디는 필수 입력 값입니다.")
    @Size(min = 4, max = 50, message = "아이디는 4~50 자여야 합니다.")
    private String loginId;

    @NotBlank(message = "비밀번호는 필수 입력 값입니다.")
    @Size(min = 8, max = 18, message = "비밀번호는 8~18자여야 합니다.")
    private String password;

    @NotBlank(message = "사용자 이름은 필수 입력 값입니다.")
    @Size(max = 100, message = "사용자 이름은 100자 이하여야 합니다.")
    private String userName;

    @NotBlank(message = "유효한 이메일 주소를 입력해주세요.")
    @Email(message = "유효한 이메일 주소를 입력해주세요.")
    @Size(min = 3, max = 255, message = "이메일은 3~255자 자여야 합니다.")
    private String email;
    //Getters
    public String getLoginId() {
        return loginId;
    }

    public String getPassword() {
        return password;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    //Setters
    public void setLoginId(String loginId) {
        this.loginId = loginId;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    //DTO에서 길이를 제한하는데도 DB에서 길이를 제한하는 이유
    //실제로 정보를 가지는건 DB이기 때문에 DB에서 길이를 제한 하는것이 안전함
    //@Email과 @NotBlank를 동시에 사용하는 이유
    //@NotBlank로는 Email의 서식을 충족했는지 알수 없음
    //아이디 중복 검증을 Validation이 아닌 UserService에서 처리하는 이유
    //validation은 단순히 입력값을 검증하는 역할만 하기 때문 비었는지 잘못 적지는 않는지
}
