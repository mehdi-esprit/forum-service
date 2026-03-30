package com.forum.forumservice.controller;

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
            @RequestParam UUID postId,
            @RequestParam(required = false) UUID parentId,
            @Valid @RequestBody Comment comment) {

        Comment created = commentService.createComment(postId, comment, parentId);
        return ResponseEntity.status(201).body(created); // ✔️ 201 Created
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
            @PathVariable UUID id,
            @Valid @RequestBody Comment comment) {

        Comment updated = commentService.updateComment(id, comment);
        return ResponseEntity.ok(updated); // ✔️ 200 OK
    }

    // 🔥 DELETE COMMENT (soft delete)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable UUID id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build(); // ✔️ 204 No Content
    }
}