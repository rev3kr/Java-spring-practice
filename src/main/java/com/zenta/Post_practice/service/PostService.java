package com.zenta.Post_practice.service;

import com.zenta.Post_practice.dto.PostUpdateRequestDto;
import com.zenta.Post_practice.dto.PostCreateRequestDto;
import com.zenta.Post_practice.entity.Post;
import com.zenta.Post_practice.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service // 이 클래스가 비즈니스 로직을 담당하는 Service임을 알림
public class PostService {

    private PostRepository postRepository;

    // 생성자 주입 사용 권장
    // PostService를 만들 때, 자동으로 PostRepository 연결
    @Autowired
    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // 게시글 1개 작성
    @Transactional // 데이터베이스 변경 작업 시 필요
    public Post createPost(PostCreateRequestDto requestDto) {
        Post newPost = new Post(requestDto.getTitle(), requestDto.getContent()); // 1. DTO를 엔티티로 변환
        return postRepository.save(newPost); // 2. Repository를 이용해 DB에 저장
    }

    // 게시글 1개 조회
    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID에 해당하는 게시글을 찾을 수 없습니다: " + id));
    }

    // 모든 게시글 조회
    // @return 게시글 리스트
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    // 게시글 수정
    @Transactional
    public Post updatePost(Long id, PostUpdateRequestDto requestDto) {
        Post postToUpdate = getPostById(id);    // 1. 수정할 게시글 찾아옴
        postToUpdate.update(requestDto.getTitle(), requestDto.getContent()); // 2. 엔티티에 만들어둔 update 메소드 호출하여 값 변경
        return postToUpdate; // 3. @Transactional 덕분에 메소드 끝나면 자동으로 디비에 반영
    }

    // 게시글 삭제
    @Transactional
    public void deletePost(Long id) {
        Post post = getPostById(id); // 1. 삭제할 게시글이 존재하는지 먼저 확인
        postRepository.delete(post); // 2. Repository를 이용해 ID로 DB에서 삭제 (.deleteById(id) 사용 가능)
    }
}
