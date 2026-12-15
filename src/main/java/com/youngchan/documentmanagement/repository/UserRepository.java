package com.youngchan.documentmanagement.repository;

//신규사용자가 회원가입때 기존 사용자의 아이디 또는 이메일과 중복되는 경우 가입을 제안해야함

//User를 import하는 이유 : 신규 사용자가 회원가입을 시도해야함으로 User 엔티티에 대한 데이터베이스 접근 기능을 구현해야함
import com.youngchan.documentmanagement.dto.ApproverCandidateResponse;
import com.youngchan.documentmanagement.entity.User;
// JpaRepository를 상속받아 User 엔티티에 대한 CRUD 기능을 제공
//JpaRepository는 Spring Data JPA에서 제공하는 인터페이스로, 데이터베이스에 대한 CRUD(Create, Read, Update, Delete) 기능을 제공하는 Repository를 생성할 때 사용됩니다.
//JpaRepository를 상속받으면 기본적인 CRUD 메서드가 자동으로 구현되며, 추가적인 쿼리 메서드를 정의할 수도 있습니다.
//CRUD(Create, Read, Update, Delete) 기능을 제공하는 JpaRepository를 상속받아 User 엔티티에 대한 데이터베이스 접근 기능을 구현
//JpaRepository를 import하는 이유 기존 사용자의 아이디 또는 이메일과 중복되는 경우 가입을 제안해야함
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

//아이디가 중복 되는지 확인하려면 어떤 자료형을 반환해야하는지 고민해야함 : true/false를 반환하는 boolean 자료형을 반환해야함
//존재의 여부만 확인하는것
//로그인 ID로 사용자를 조회했는데 해당 사용자가 없다면 어떻게 처리해야하는지 고민해야함 : null을 반환해야함
//Repository에서 중복 여부를 확인하는 것과 실제 회원가입을 제한하는 것은 같은 역할인가? :
// Repository에서 중복 여부를 확인하는 것과 실제 회원가입을 제한하는 것은 다른 역할임.
// Repository는 데이터베이스에 접근하여 중복 여부를 확인하는 역할을 수행하고, 실제 회원가입을 제한하는 것은 서비스 계층에서 처리해야함
public interface UserRepository extends JpaRepository<User, Long> {
    //existsBy는 사용자가 있는지 확인
    boolean existsByLoginId(String  loginId);
    boolean existsByEmail(String email);
    //로그인 ID를 이용하여 사용자 정보를 조회하는 메서드구현
    //사용자가 아이디와 비밀번호를 입력했어. existsByLoginId()를 통해 아이디가 존재한다는 사실을 확인했을때
    //아이디가 존재한다는 사실만으로 비밀번호가 일치하는지 확인할 수 있을까?
    //일치하는지는 FindByLoginId()를 통해 해당 사용자의 정보를 조회한 후, 입력한 비밀번호와 데이터베이스에 저장된 비밀번호를 비교할 수  있다면 이렇게 비교해야지
    //User로 반환 할 수 있지만 java에서는 값이 존재하지 않을 가능성을 명시적으로 표현하기 위해 Optional<User>로 반환하는 것이 좋음
    //Optional<User>는 User 객체가 존재할 수도 있고, 존재하지 않을 수도 있음을 나타내는 컨테이너 객체임
    Optional<User> findByLoginId(String loginId);
    Optional<User> findByEmail(String email);
//Optional<User>를 반환하는 메서드를 호출했을 때 사용자가 존재하지 않는다면, Service에서는 어떻게 그 사실을 확인할 수 있을까:
//Optional을 반환하는 메서드는 값이 없을 때 보통 null 대신 Optional.empty()를 반환하므로,
// 직접 Optional.of(User)로 감쌀 필요는 없습니다
    @Query("""
    SELECT new com.youngchan.documentmanagement.dto.ApproverCandidateResponse(
        u.userId, u.loginId, u.userName
        )
    FROM User u
    WHERE u.loginId <> :loginId
        AND u.status = 'ACTIVE'
    ORDER BY u.userName ASC, u.userId ASC
    """)
    List<ApproverCandidateResponse> findApproverCandidates(@Param("loginId") String loginId);
}

