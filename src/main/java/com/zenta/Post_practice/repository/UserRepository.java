package com.zenta.Post_practice.repository;

import com.zenta.Post_practice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. email로 사용자를 찾는 메소드 (중복 검사 및 로그인 시)
    Optional<User> findByEmail(String email);

    // 2. nickname으로 사용자를 찾는 메소드 (중복 검사 시)
    Optional<User> findByNickname(String nickname);
}
