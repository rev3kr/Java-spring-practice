package com.zenta.Post_practice.repository;

import com.zenta.Post_practice.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // 이 파일이 DB와 통신하는 Repo임을 알림
public interface PostRepository extends JpaRepository<Post, Long> {

    // JpaRepository<[어떤 Entity 관리], [해당 Entity의 ID 필드 타입]>
    // save(Post post) : C
    // findAll() : R
    // findById(Long id) : R
    // delete(Post post) : D
    // U는 findById로 불러와 내용 변경 후 save

}
