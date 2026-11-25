package com.youngchan.documentmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//BCryptPasswordEncoder를 사용하기 위해 import

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

//@Configuration과 @Bean은 각각 어떤 역할을 하는가?
//@Configuration은 해당 클래스가 Spring의 설정 클래스임을 나타내며, @Bean은 해당 메서드가 반환하는 객체를 Spring의 Bean으로 등록함을 나타냄
//@Configuration 어노테이션을 사용하여 해당 클래스가 Spring의 설정 클래스임을 나타냄
//Spring의 설정 클래스란, 애플리케이션의 설정 정보를 담고 있는 클래스를 의미함.
// 이 클래스는 Spring이 관리하는 Bean을 정의하고, 애플리케이션의 동작 방식을 설정하는 역할을 수행
//Spring은 @Configuration 어노테이션이 붙은 클래스를 스캔하여 Bean을 생성하고,
// 애플리케이션 컨텍스트에 등록함으로써 다른 클래스에서 해당 Bean을 주입받아 사용할 수 있도록 함
//@Configuration 어노테이션을 사용한다는 것은 PasswordConfig 클래스를 Configuration라는 키워드로 사용해서 클래스 자체를 다향하게 사용하도록 한다는 것인가?
//@Configuration 어노테이션을 사용한다는 것은 PasswordConfig 클래스를 Spring의 설정 클래스(Configuration class)로 사용하여, 해당 클래스에서 정의한 Bean들을 Spring의 애플리케이션 컨텍스트에 등록하고 관리하도록 한다는 의미임

@Configuration
public class PasswordConfig {
    //PasswordEncoder를 Bean으로 등록하여 Spring Security에서 사용할 수 있도록 설정
    //PasswordEncoder는 비밀번호를 암호화하고 검증하는 기능을 제공하는 인터페이스임
    //Bean으로 등록하면 Spring이 관리하는 객체로 만들어서 다른 곳에서 주입받아 사용할 수 있음
    // UserService에서 직접 new BCryptPasswordEncoder()를 사용하지 않고 Bean으로 등록하는 이유는?
    //1. 재사용성: Bean으로 등록하면 다른 클래스에서도 동일한 PasswordEncoder를 주입받아 사용할 수 있어 코드의 재사용성이 높아짐
    //2. 유지보수성: PasswordEncoder를 Bean으로 등록하면, 나중에 다른 암호화 알고리즘으로 변경할 때, Bean 설정만 수정하면 되므로 유지보수성이 높아짐
    //3. 테스트 용이성: Bean으로 등록하면, 테스트 시에 Mock 객체를 주입하여 테스트할 수 있어 테스트 용이성이 높아짐
    //4. Spring Security와의 통합: Spring Security는 PasswordEncoder를 Bean으로 등록하여 사용하도록 설계되어 있으므로,
    // Bean으로 등록하면 Spring Security와의 통합이 용이해짐
    //5. 의존성 주입(DI) 활용: Bean으로 등록하면, Spring의 의존성 주입(DI) 기능을 활용하여 필요한 곳에 PasswordEncoder를 주입받아 사용할 수 있어 코드의 결합도를 낮출 수 있음
    //결국 Bean으로 등록 한다는 것은 Bean이라는 키워드를 통해서 passwordEncoder를 다양하게 사용할 수 있도록 한다는 것
    @Bean
    //PasswordEncoder와 BCryptPasswordEncoder의 관계
    //PasswordEncoder는 인터페이스이고, BCryptPasswordEncoder는 PasswordEncoder 인터페이스를 구현한 클래스임
    public PasswordEncoder passwordEncoder() {
        //BCryptPasswordEncoder는 비밀번호를 해시화하여 안전하게 저장하고, 검증할 수 있는 기능을 제공
        return new BCryptPasswordEncoder();
    }

}
