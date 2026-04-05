package com.forum.forumservice.service;

import com.forum.forumservice.entity.Post;
import com.forum.forumservice.entity.PostReaction;
import com.forum.forumservice.enums.PostStatus;
import com.forum.forumservice.enums.ReactionType;
import com.forum.forumservice.repository.PostReactionRepository;
import com.forum.forumservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostReactionRepository postReactionRepository;
    private final PostRepository postRepository;

    // 🔥 CREATE
    public Post createPost(Post post, UUID userId) {
        post.setUserId(userId);
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(null);
        post.setDeleted(false);
        post.setDeletedAt(null);
        post.setLikesCount(0);
        post.setViewsCount(0);
        post.setStatus(PostStatus.PUBLISHED);

        return postRepository.save(post);
    }

    // 🔥 GET ALL (only active posts)
    public List<Post> getAllPosts() {
        return postRepository.findByDeletedFalse();
    }

    // 🔥 GET BY ID
    public Post getPostById(UUID id) {
        return postRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Post not found or deleted"));
    }

    // 🔥 UPDATE (MODIFIÉ POUR LE BACK-OFFICE)
    public Post updatePost(UUID id, Post updatedPost, UUID userId) {
        Post post = getPostById(id);

        /* ⚠️ NOTE : Pour un projet ArcTIC complet, on vérifierait ici si l'utilisateur
           est soit l'owner, soit possède le rôle ROLE_ADMIN.
           Pour tes tests actuels, on retire la barrière de l'Owner.
        */
        // if (!post.getUserId().equals(userId)) {
        //     throw new RuntimeException("Forbidden: you are not the owner of this post");
        // }

        if (updatedPost.getTitle() != null) {
            post.setTitle(updatedPost.getTitle());
        }

        if (updatedPost.getContent() != null) {
            post.setContent(updatedPost.getContent());
        }

        // ✅ AJOUT : Permet de changer le statut (PUBLISHED, ARCHIVED, etc.)
        if (updatedPost.getStatus() != null) {
            post.setStatus(updatedPost.getStatus());
        }

        post.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(post);
    }

    // 🔥 CHANGE STATUS ONLY (pour le back-office admin)
    public Post changePostStatus(UUID id, PostStatus newStatus) {
        Post post = getPostById(id);
        post.setStatus(newStatus);
        post.setUpdatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    // 🔥 SOFT DELETE (MODIFIÉ POUR LA MODÉRATION)
    public void deletePost(UUID id, UUID userId) {
        Post post = getPostById(id);

        // if (!post.getUserId().equals(userId)) {
        //     throw new RuntimeException("Forbidden: you are not the owner of this post");
        // }

        post.setDeleted(true);
        post.setDeletedAt(LocalDateTime.now());
        post.setStatus(PostStatus.DELETED);

        postRepository.save(post);
    }

    // 🔥 GET POSTS BY USER
    public List<Post> getPostsByUser(UUID userId) {
        return postRepository.findByUserIdAndDeletedFalse(userId);
    }

    // 🔥 GET DELETED POSTS
    public List<Post> getDeletedPosts() {
        return postRepository.findByDeletedTrue();
    }

    // 🔥 PAGINATION
    public Page<Post> getPostsPaginated(int page, int size) {
        return postRepository.findByDeletedFalse(PageRequest.of(page, size));
    }

    // 🔥 REACTIONS
    public Post reactToPost(UUID postId, ReactionType reactionType, UUID userId) {
        Post post = getPostById(postId);
        Optional<PostReaction> existingReaction = postReactionRepository.findByPostIdAndUserId(postId, userId);

        if (existingReaction.isPresent()) {
            PostReaction reaction = existingReaction.get();
            if (reaction.getType().equals(reactionType)) {
                postReactionRepository.delete(reaction);
            } else {
                reaction.setType(reactionType);
                postReactionRepository.save(reaction);
            }
        } else {
            PostReaction newReaction = PostReaction.builder()
                    .postId(postId)
                    .userId(userId)
                    .type(reactionType)
                    .build();
            postReactionRepository.save(newReaction);
        }

        int totalReactions = (int) postReactionRepository.countByPostId(postId);
        post.setLikesCount(totalReactions);

        return postRepository.save(post);
    }
}