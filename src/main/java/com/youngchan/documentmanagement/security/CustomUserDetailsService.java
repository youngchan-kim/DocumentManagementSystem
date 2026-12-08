package com.youngchan.documentmanagement.security;

import com.youngchan.documentmanagement.entity.User;
import com.youngchan.documentmanagement.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
public class CustomUserDetailsService implements UserDetailsService{

    private final UserRepository userRepository;
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByLoginId(username).orElseThrow(()-> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
        return new CustomUserDetails(user);
    }
}
//CustomUserDetails에는 @Service를 붙이지 않았는데 CustomUserDetailsService에는 붙이는 이유는?
//CustomUserDetails는 UserDetails 인터페이스를 구현한 클래스라서  CustomUserDetailsService는 서비스영역이라서
//Spring Bean으로 관리할 필요가 있는지, 객체가 언제 생성되는지의 차이
//loadUserByUsername()에서 직접 비밀번호를 비교하지 않는 이유는?
//loadUserByUsername는 사용자 정보를 조회하는 책임 만 지고, 비밀번호 검증은
// AuthenticationProvider가 담당하도록 역할이 분리 되어 있기 때문입니다.
//반환 자료형이 UserDetails인데 CustomUserDetails 객체를 반환할 수 있는 이유는
//CustomUserDetails implements로 구현이 되는건 UserDetails 자료형이라 같은 자료형을 취급하기 때문에
//다형성(Polymorphism)과 관련된 개념
//CustomUserDetails가 UserDetails 인터페이스를 구현했으므로 인터페이스 타입으로 참조할 수 있어. 이를 업캐스팅(Upcasting)