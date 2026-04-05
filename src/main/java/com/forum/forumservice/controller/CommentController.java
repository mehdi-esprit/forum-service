package com.forum.forumservice.controller;

import com.forum.forumservice.dto.CommentRequestDTO; // ✅ Nouvel import (assurez-vous que le package correspond au vôtre)
import com.forum.forumservice.dto.ReactionRequestDTO;
import com.forum.forumservice.entity.Comment;
import com.forum.forumservice.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/forum/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // 🔥 CREATE COMMENT (post + optional parent)
    @PostMapping
    public ResponseEntity<Comment> createComment(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestParam UUID postId,
            @RequestParam(required = false) UUID parentId,
            @Valid @RequestBody CommentRequestDTO requestDTO) { // ✅ Utilisation du DTO ici

        // ✅ Transformation du DTO en Entité Comment
        Comment comment = new Comment();
        comment.setContent(requestDTO.getContent());

        Comment created = commentService.createComment(postId, comment, parentId, userId);
        return ResponseEntity.status(201).body(created);
    }

    // 🔥 GET COMMENTS BY POST
    @GetMapping("/post/{postId}")
    public ResponseEntity<List<Comment>> getCommentsByPost(@PathVariable UUID postId) {
        List<Comment> comments = commentService.getCommentsByPost(postId);
        return ResponseEntity.ok(comments);
    }

    // 🔥 UPDATE COMMENT
    @PutMapping("/{id}")
    public ResponseEntity<Comment> updateComment(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody CommentRequestDTO requestDTO) { // ✅ Utilisation du DTO ici

        // ✅ Transformation du DTO en Entité Comment
        Comment comment = new Comment();
        comment.setContent(requestDTO.getContent());

        Comment updated = commentService.updateComment(id, comment, userId);
        return ResponseEntity.ok(updated);
    }

    // 🔥 DELETE COMMENT (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id) {

        commentService.deleteComment(id, userId);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/react")
    public ResponseEntity<Comment> reactToComment(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable UUID id,
            @Valid @RequestBody ReactionRequestDTO requestDTO) {

        Comment updatedComment = commentService.reactToComment(id, requestDTO.getType(), userId);
        return ResponseEntity.ok(updatedComment);
    }
}