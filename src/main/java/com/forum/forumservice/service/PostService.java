package com.forum.forumservice.service;

import com.forum.forumservice.entity.Post;
import com.forum.forumservice.enums.PostStatus;
import com.forum.forumservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    // 🔥 CREATE
    public Post createPost(Post post) {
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

    // 🔥 GET BY ID (only if not deleted)
    public Post getPostById(UUID id) {
        return postRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Post not found or deleted"));
    }

    // 🔥 UPDATE
    public Post updatePost(UUID id, Post updatedPost) {
        Post post = getPostById(id);

        // 🔥 protéger les champs importants
        if (updatedPost.getTitle() != null) {
            post.setTitle(updatedPost.getTitle());
        }

        if (updatedPost.getContent() != null) {
            post.setContent(updatedPost.getContent());
        }

        post.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(post);
    }

    // 🔥 SOFT DELETE
    public void deletePost(UUID id) {
        Post post = getPostById(id);

        post.setDeleted(true);
        post.setDeletedAt(LocalDateTime.now());
        post.setStatus(PostStatus.DELETED); // 🔥 important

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

    // 🔥 PAGINATION (important pour projet pro)
    public Page<Post> getPostsPaginated(int page, int size) {
        return postRepository.findByDeletedFalse(PageRequest.of(page, size));
    }
}