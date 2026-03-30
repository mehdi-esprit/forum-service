package com.forum.forumservice.controller;

import com.forum.forumservice.entity.Post;
import com.forum.forumservice.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/forum/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 🔥 CREATE
    @PostMapping
    public ResponseEntity<Post> createPost(@Valid @RequestBody Post post) {
        Post createdPost = postService.createPost(post);
        return ResponseEntity.status(201).body(createdPost);
    }

    // 🔥 GET ALL
    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    // 🔥 GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable UUID id) {
        return ResponseEntity.ok(postService.getPostById(id));
    }

    // 🔥 UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Post> updatePost(
            @PathVariable UUID id,
            @Valid @RequestBody Post post) {

        return ResponseEntity.ok(postService.updatePost(id, post));
    }

    // 🔥 DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable UUID id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

    // 🔥 GET POSTS BY USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Post>> getPostsByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(postService.getPostsByUser(userId));
    }

    // 🔥 GET DELETED POSTS
    @GetMapping("/deleted")
    public ResponseEntity<List<Post>> getDeletedPosts() {
        return ResponseEntity.ok(postService.getDeletedPosts());
    }

    // 🔥 PAGINATION (IMPORTANT)
    @GetMapping("/paginated")
    public ResponseEntity<Page<Post>> getPostsPaginated(
            @RequestParam int page,
            @RequestParam int size) {

        return ResponseEntity.ok(postService.getPostsPaginated(page, size));
    }
}