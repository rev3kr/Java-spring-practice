package com.zenta.Post_practice.controller;

import com.zenta.Post_practice.dto.PostCreateRequestDto;
import com.zenta.Post_practice.service.PostService;
import com.zenta.Post_practice.dto.PostUpdateRequestDto;
import com.zenta.Post_practice.entity.Post;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController // 이 클래스가 REST API의 컨트롤러임을 선언
public class PostController {

    private final PostService postService;

    // 생성자 주입
    // PostController를 만들 때, PostService를 자동으로 연결
    @Autowired
    public PostController(PostService postService) {
        this.postService = postService;
    }

    // "GET /posts"
    // @return 모든 게시글 리스트 (JSON 형태)
    @GetMapping("/posts")
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }
    // "GET /posts/{id}"
    @GetMapping("/posts/{id}")
    public Post getPostById(@PathVariable Long id) {
        // @PathVariable : URL의 id 값이 Long id 변수에 매핑
        return postService.getPostById(id);
    }

    // "POST /posts"
    @PostMapping("/posts")
    public Post createPost(@RequestBody PostCreateRequestDto requestDto) {
        // @RequestBody : 요청의 본문에 담긴 JSON 데이터를 Dto 객체로 변환
        return postService.createPost(requestDto);
    }

    // "PUT /posts/{id}"
    @PutMapping("/posts/{id}")
    public Post updatePost(
            @PathVariable Long id,
            @RequestBody PostUpdateRequestDto requestDto) {
        return postService.updatePost(id, requestDto);
    }

    // "DELETE /posts/{id}"
    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build(); // 삭제 후 204 No Content 응답 반환
    }
}
