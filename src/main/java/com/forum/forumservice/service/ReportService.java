package com.forum.forumservice.service;

import com.forum.forumservice.entity.Report;
import com.forum.forumservice.enums.ReportStatus;
import com.forum.forumservice.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    // 🔥 CREATE REPORT
    public Report createReport(Report report, UUID reporterId) { // ✅ Ajout de reporterId en paramètre

        // 🔥 validation : soit post soit comment
        if (report.getPostId() == null && report.getCommentId() == null) {
            throw new RuntimeException("Report must target a post or a comment");
        }

        report.setReporterId(reporterId); // ✅ Sécurité : on force l'ID de l'utilisateur provenant du token
        report.setStatus(ReportStatus.PENDING);
        report.setCreatedAt(LocalDateTime.now());

        return reportRepository.save(report);
    }

    // 🔥 GET ALL REPORTS
    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    // 🔥 GET PENDING
    public List<Report> getPendingReports() {
        return reportRepository.findByStatus(ReportStatus.PENDING);
    }

    // 🔥 MARK AS REVIEWED
    public Report markAsReviewed(UUID id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        report.setStatus(ReportStatus.REVIEWED);

        return reportRepository.save(report);
    }
}