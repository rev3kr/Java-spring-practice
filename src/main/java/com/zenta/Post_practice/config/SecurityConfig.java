package com.zenta.Post_practice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 1. CSRF(Cross-Site Request Forgery) 보호 비활성화 (postman test)
        http.csrf(csrf -> csrf.disable());

        // 2. 세션 관리 정책 설정 - Spring Security가 세션을 만들지도, 사용하지도 않게 설정
        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // 3. URL별 접근 권한 설정
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/users/signup").permitAll() // 주소 모든 사용자 접근 허용
                .requestMatchers("/users/login").permitAll()
                .anyRequest().authenticated() // 이외 모든 요청은 인증
        );

        // 4. 설정된 HttpSecurity 객체 빌드
        return http.build();
    }
}
