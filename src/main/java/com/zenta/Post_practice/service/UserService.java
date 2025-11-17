package com.zenta.Post_practice.service;

import com.zenta.Post_practice.config.jwt.JwtUtil;
import com.zenta.Post_practice.dto.LoginRequestDto;
import com.zenta.Post_practice.entity.UserRoleEnum;
import com.zenta.Post_practice.dto.SignUpRequestDto;
import com.zenta.Post_practice.repository.UserRepository;
import com.zenta.Post_practice.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Transactional
    public User signUp(SignUpRequestDto requestDto) {
        // DTO에서 정보 가져오기
        String email = requestDto.getEmail();
        String nickname = requestDto.getNickname();

        // 3. 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(requestDto.getPassword());

        // 1. 중복 이메일 확인
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        // 2. 중복 닉네임 확인
        if (userRepository.findByNickname(nickname).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 닉네임입니다.");
        }

        // 4. 사용자 객체 생성
        User newUser = new User(
                email,
                encodedPassword,
                nickname,
                UserRoleEnum.USER
        );

        // 5. DB에 저장
        return userRepository.save(newUser);
    }

    public String login(LoginRequestDto requestDto) {
        String email = requestDto.getEmail();
        String password = requestDto.getPassword();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("등록되지 않은 사용자입니다."));

        // 비밀번호 비교 (사용자 원본 비번 vs DB 저장 비번)
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        return jwtUtil.createToken(user.getEmail(), user.getRole());
    }
}
