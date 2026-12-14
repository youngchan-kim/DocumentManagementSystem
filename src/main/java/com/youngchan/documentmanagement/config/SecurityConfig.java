package com.youngchan.documentmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;


@Configuration      //Spring Bean을 등록하는 설정 클래스 지정
@EnableWebSecurity  //Spring Security의 웹 보안 설정 활성화
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/users/register","/login", "/register", "/css/**","/js/**")
                                .permitAll()
                                .anyRequest()
                                .authenticated()
                        //anyRequest()이후에 새로운 requestMatchersr()를 등록하면 설정 오류가 발생
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/documents",false)
                        .failureUrl("/login?error")
                        .permitAll())

                .logout(logout->logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID"))
        ;

        return http.build();
    }
}
