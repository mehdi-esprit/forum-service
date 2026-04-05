package com.forum.forumservice.service;

import com.forum.forumservice.entity.Comment;
import com.forum.forumservice.entity.CommentReaction;
import com.forum.forumservice.entity.Post;
import com.forum.forumservice.enums.ReactionType;
import com.forum.forumservice.repository.CommentReactionRepository;
import com.forum.forumservice.repository.CommentRepository;
import com.forum.forumservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final CommentReactionRepository commentReactionRepository;
    // 🔥 CREATE COMMENT (post + optional parent)
    public Comment createComment(UUID postId, Comment comment, UUID parentId, UUID userId) {

        Post post = postRepository.findByIdAndDeletedFalse(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        comment.setPost(post);
        comment.setUserId(userId); // 🔥 extrait du JWT via le controller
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
    public Comment updateComment(UUID id, Comment updated, UUID userId) {
        Comment comment = commentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("Forbidden: you are not the owner of this comment");
        }

        comment.setContent(updated.getContent());
        comment.setUpdatedAt(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    // 🔥 DELETE COMMENT (soft delete)
    public void deleteComment(UUID id, UUID userId) {
        Comment comment = commentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("Forbidden: you are not the owner of this comment");
        }

        comment.setDeleted(true);

        commentRepository.save(comment);
    }
    public Comment reactToComment(UUID commentId, ReactionType reactionType, UUID userId) {
        // 1. Récupérer le commentaire
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        // 2. Chercher la réaction existante
        Optional<CommentReaction> existingReaction = commentReactionRepository.findByCommentIdAndUserId(commentId, userId);

        if (existingReaction.isPresent()) {
            CommentReaction reaction = existingReaction.get();
            if (reaction.getType().equals(reactionType)) {
                // Même emoji -> On retire la réaction
                commentReactionRepository.delete(reaction);
            } else {
                // Emoji différent -> On met à jour
                reaction.setType(reactionType);
                commentReactionRepository.save(reaction);
            }
        } else {
            // Nouvelle réaction
            CommentReaction newReaction = CommentReaction.builder()
                    .commentId(commentId)
                    .userId(userId)
                    .type(reactionType)
                    .build();
            commentReactionRepository.save(newReaction);
        }

        // 3. Mettre à jour le compteur dans le commentaire
        comment.setLikesCount((int) commentReactionRepository.countByCommentId(commentId));

        return commentRepository.save(comment);
    }
}