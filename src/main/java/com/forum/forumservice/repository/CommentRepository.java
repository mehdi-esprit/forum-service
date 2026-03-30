package com.forum.forumservice.repository;

import com.forum.forumservice.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommentRepository extends JpaRepository<Comment, UUID> {

    // 🔥 GET COMMENT BY ID (only active)
    Optional<Comment> findByIdAndDeletedFalse(UUID id);

    // 🔥 GET ALL COMMENTS OF A POST
    List<Comment> findByPost_IdAndDeletedFalse(UUID postId);

    // 🔥 GET MAIN COMMENTS (no parent)
    List<Comment> findByPost_IdAndParentIsNullAndDeletedFalse(UUID postId);

    // 🔥 GET REPLIES OF A COMMENT
    List<Comment> findByParent_IdAndDeletedFalse(UUID parentId);
}