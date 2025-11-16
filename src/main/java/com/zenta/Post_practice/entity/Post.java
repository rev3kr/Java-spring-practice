package com.zenta.Post_practice.entity;

import jakarta.persistence.*;
import lombok.Getter; // Lombok : 각 필드의 Getter 자동 생성
import lombok.NoArgsConstructor; // Lombok : 기본 생성자 자동 생성
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@Entity // 이 클래스가 DB 테이블과 1:1 매칭되는 엔티티임을 선언
public class Post {

    @Id // 이 필드가 기본키임을 나타냄
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID 값을 DB가 알아서 1씩 증가
    private Long id;

    @Column(nullable = false, length = 255) // null 비허용, 길이 255 제한
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT") // null 비허용, 긴 텍스트 타입
    private String content;

    @CreationTimestamp // 데이터가 생성될 때의 시간 자동 저장
    private LocalDateTime createAt;

    public Post(String title, String content) {
        this.title = title;
        this.content = content;
    }

    // 게시글 수정 메소드
    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }
}