package com.forum.forumservice.repository;

import com.forum.forumservice.entity.PostReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface PostReactionRepository extends JpaRepository<PostReaction, UUID> {

    // Pour vérifier si l'utilisateur a déjà réagi à ce post
    Optional<PostReaction> findByPostIdAndUserId(UUID postId, UUID userId);

    // Pour compter combien de réactions au total sur un post
    long countByPostId(UUID postId);
}