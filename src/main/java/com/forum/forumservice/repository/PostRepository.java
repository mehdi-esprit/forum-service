package com.forum.forumservice.repository;

import com.forum.forumservice.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {

    // 🔥 GET ALL ACTIVE POSTS
    List<Post> findByDeletedFalse();

    // 🔥 GET DELETED POSTS
    List<Post> findByDeletedTrue();

    // 🔥 GET POSTS BY USER
    List<Post> findByUserIdAndDeletedFalse(UUID userId);

    // 🔥 GET POST BY ID (ONLY ACTIVE)
    Optional<Post> findByIdAndDeletedFalse(UUID id);

    // 🔥 PAGINATION
    Page<Post> findByDeletedFalse(Pageable pageable);
}