package com.forum.forumservice.service;

import com.forum.forumservice.entity.Comment;
import com.forum.forumservice.entity.Post;
import com.forum.forumservice.repository.CommentRepository;
import com.forum.forumservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    // 🔥 CREATE COMMENT (post + optional parent)
    public Comment createComment(UUID postId, Comment comment, UUID parentId) {

        Post post = postRepository.findByIdAndDeletedFalse(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        comment.setPost(post);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setDeleted(false);

        // 🔥 gérer reply
        if (parentId != null) {
            Comment parent = commentRepository.findByIdAndDeletedFalse(parentId)
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));

            comment.setParent(parent);
        }

        return commentRepository.save(comment);
    }

    // 🔥 GET COMMENTS BY POST (ONLY MAIN COMMENTS)
    public List<Comment> getCommentsByPost(UUID postId) {
        return commentRepository.findByPost_IdAndParentIsNullAndDeletedFalse(postId);
    }

    // 🔥 UPDATE COMMENT
    public Comment updateComment(UUID id, Comment updated) {
        Comment comment = commentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        comment.setContent(updated.getContent());
        comment.setUpdatedAt(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    // 🔥 DELETE COMMENT (soft delete)
    public void deleteComment(UUID id) {
        Comment comment = commentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        comment.setDeleted(true);

        commentRepository.save(comment);
    }
}