package com.forum.forumservice.controller;

import com.forum.forumservice.dto.ReportRequestDTO;
import com.forum.forumservice.entity.Report;
import com.forum.forumservice.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/forum/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // 🔥 CREATE REPORT
    @PostMapping
    public ResponseEntity<Report> createReport(
            @RequestHeader("X-User-Id") UUID reporterId,
            @Valid @RequestBody ReportRequestDTO requestDTO) {

        // Transformation du DTO en Entité
        Report report = new Report();
        report.setPostId(requestDTO.getPostId());
        report.setCommentId(requestDTO.getCommentId());
        report.setReason(requestDTO.getReason());
        report.setDescription(requestDTO.getDescription());

        // Appel au service avec l'entité et l'ID du créateur
        return ResponseEntity.status(201).body(reportService.createReport(report, reporterId));
    }

    // 🔥 GET ALL
    @GetMapping
    public ResponseEntity<List<Report>> getAllReports() {
        return ResponseEntity.ok(reportService.getAllReports());
    }

    // 🔥 GET PENDING
    @GetMapping("/pending")
    public ResponseEntity<List<Report>> getPendingReports() {
        return ResponseEntity.ok(reportService.getPendingReports());
    }

    // 🔥 MARK REVIEWED
    @PutMapping("/{id}/review")
    public ResponseEntity<Report> markReviewed(@PathVariable UUID id) {
        return ResponseEntity.ok(reportService.markAsReviewed(id));
    }
}