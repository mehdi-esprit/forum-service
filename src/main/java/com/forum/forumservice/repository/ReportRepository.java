package com.forum.forumservice.repository;

import com.forum.forumservice.entity.Report;
import com.forum.forumservice.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, UUID> {

    List<Report> findByStatus(ReportStatus status);

    List<Report> findByPostId(UUID postId);

    List<Report> findByCommentId(UUID commentId);
}
