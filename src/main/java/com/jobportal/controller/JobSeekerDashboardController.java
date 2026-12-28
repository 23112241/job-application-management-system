package com.jobportal.controller;

import com.jobportal.dto.JobSeekerApplicationStatsResponse;
import com.jobportal.dto.JobSeekerDashboardResponse;
import com.jobportal.dto.JobSeekerRecentApplicationResponse;
import com.jobportal.service.JobSeekerDashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users/dashboard")
@PreAuthorize("hasRole('JOB_SEEKER')")
public class JobSeekerDashboardController {

    private final JobSeekerDashboardService dashboardService;

    public JobSeekerDashboardController(JobSeekerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<JobSeekerDashboardResponse> getSummary(@AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getSummary(userDetails.getUsername()));
    }

    @GetMapping("/application-stats")
    public ResponseEntity<List<JobSeekerApplicationStatsResponse>> getApplicationStats(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getApplicationStats(userDetails.getUsername()));
    }

    @GetMapping("/recent-applications")
    public ResponseEntity<List<JobSeekerRecentApplicationResponse>> getRecentApplications(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(dashboardService.getRecentApplications(userDetails.getUsername()));
    }

    @GetMapping("/applications")
    public ResponseEntity<Page<JobSeekerRecentApplicationResponse>>
    getMyApplications(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page < 0 || size < 1 || size > 100) {throw new IllegalArgumentException(
                "Invalid pagination parameters");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));

        return ResponseEntity.ok(dashboardService.getMyApplications(userDetails.getUsername(), pageable));
    }
}
