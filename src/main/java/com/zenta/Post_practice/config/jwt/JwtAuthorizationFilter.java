package com.zenta.Post_practice.config.jwt;

import com.zenta.Post_practice.entity.User;
import com.zenta.Post_practice.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Slf4j(topic = "JWT 검증 및 인가")
@Component
@RequiredArgsConstructor
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {

        // 1. 클라이언트의 요청에서 헤더 값을 꺼내 토큰 값 가져오기
        String tokenValue = request.getHeader(JwtUtil.AUTHORIZATION_HEADER);

        // 2. 토큰이 존재하고, "Bearer " 로 시작하는지 확인
        if (StringUtils.hasText(tokenValue) && tokenValue.startsWith(JwtUtil.BEARER_PREFIX)) {

            // 3. "Bearer " 접두사 제거
            tokenValue = jwtUtil.stripBearerPrefix(tokenValue);

            // 4. 토큰 검증
            if (!jwtUtil.validateToken(tokenValue)) {
                log.error("Token Error");
                // 토큰 유효하지 않으면 다음 필터로 넘김
                chain.doFilter(request, response);
            }

            // 5. 토큰에서 사용자 정보 가져오기
            Claims info = jwtUtil.getClaimsFromToken(tokenValue);

            try {
                setAuthentication(info.getSubject()); // 6. 인증 처리
            } catch (Exception e) {
                log.error(e.getMessage());
                return;
            }
        }

        // 7. 다음 필터로 넘기기
        chain.doFilter(request, response);
    }

    public void setAuthentication(String email) { // 인증 처리 메소드 - SecurityContextHolder에 인증 객체 저장

        // 1. SecurityContext 생성
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        // 2. 인증 객체 생성
        Authentication authentication = createAuthentication(email);

        // 3. Context에 인증 객체 담기
        context.setAuthentication(authentication);

        // 4. SecurityContextHolder에 Context 담기 - Spring Security가 인증된 사용자로 인식
        SecurityContextHolder.setContext(context);
    }

    public Authentication createAuthentication(String email) { // 인증 객체 생성
        // DB에서 사용자 조회
        User user = userRepository.findByEmail(email).orElseThrow(() -> new NullPointerException("사용자를 찾을 수 없습니다."));

        // UserDetails 객체로 변환 - Spring Security용 유저 객체
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                // 권한 설정 (UserRoleEnum -> GrantedAuthority)
                java.util.Collections.emptyList()
        );

        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }
}
