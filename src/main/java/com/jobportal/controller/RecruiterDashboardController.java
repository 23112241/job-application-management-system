package com.jobportal.controller;

import com.jobportal.dto.ApplicationStatusStatsResponse;
import com.jobportal.dto.RecentApplicationResponse;
import com.jobportal.dto.RecruiterDashboardResponse;
import com.jobportal.dto.RecruiterJobStatsResponse;
import com.jobportal.service.RecruiterDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recruiter/dashboard")
@PreAuthorize("hasRole('RECRUITER')")
public class RecruiterDashboardController {

    private final RecruiterDashboardService dashboardService;

    public RecruiterDashboardController(RecruiterDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<RecruiterDashboardResponse> getSummary(@AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getSummary(userDetails.getUsername()));
    }

    @GetMapping("/application-stats")
    public ResponseEntity<List<ApplicationStatusStatsResponse>>
    getApplicationStats(@AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getApplicationStats(userDetails.getUsername()));
    }

    @GetMapping("/recent-applications")
    public ResponseEntity<List<RecentApplicationResponse>>
    getRecentApplications(@AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getRecentApplications(userDetails.getUsername()));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<RecruiterJobStatsResponse>>
    getJobStats(@AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getJobStats(userDetails.getUsername()));
    }
}