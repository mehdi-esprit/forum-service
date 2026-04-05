package com.forum.forumservice.controller;

import com.forum.forumservice.dto.PostRequestDTO; // ✅ Import du DTO
import com.forum.forumservice.dto.ReactionRequestDTO;
import com.forum.forumservice.entity.Post;
import com.forum.forumservice.enums.PostStatus;
import com.forum.forumservice.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/forum/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // 🔥 CREATE
    @PostMapping
    public ResponseEntity<Post> createPost(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody PostRequestDTO requestDTO) { // ✅ Utilisation du DTO

        // Transformation DTO -> Entité
        Post post = new Post();
        post.setTitle(requestDTO.getTitle());
        post.setContent(requestDTO.getContent());

        Post createdPost = postService.createPost(post, userId);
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
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody PostRequestDTO requestDTO) { // ✅ Utilisation du DTO

        // Transformation DTO -> Entité
        Post post = new Post();
        post.setTitle(requestDTO.getTitle());
        post.setContent(requestDTO.getContent());
        post.setStatus(requestDTO.getStatus()); // ✅ Transférer le statut du DTO vers l'entité

        return ResponseEntity.ok(postService.updatePost(id, post, userId));
    }

    // 🔥 CHANGE STATUS (ADMIN - Endpoint dédié)
    @PatchMapping("/{id}/status")
    public ResponseEntity<Post> changePostStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> body) {

        String newStatus = body.get("status");
        if (newStatus == null || newStatus.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            PostStatus status = PostStatus.valueOf(newStatus);
            Post updatedPost = postService.changePostStatus(id, status);
            return ResponseEntity.ok(updatedPost);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 🔥 DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {

        postService.deletePost(id, userId);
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
    // 🔥 REACT TO POST (LIKE, LOVE, HAHA, etc.)
    @PostMapping("/{id}/react")
    public ResponseEntity<Post> reactToPost(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody ReactionRequestDTO requestDTO) {

        Post updatedPost = postService.reactToPost(id, requestDTO.getType(), userId);
        return ResponseEntity.ok(updatedPost);
    }
}