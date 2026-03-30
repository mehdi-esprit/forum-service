package com.forum.forumservice.controller;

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
    public ResponseEntity<Report> createReport(@Valid @RequestBody Report report) {
        return ResponseEntity.status(201).body(reportService.createReport(report));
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
