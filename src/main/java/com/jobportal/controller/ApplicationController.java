package com.jobportal.controller;

import com.jobportal.dto.ApplicationDetailsResponse;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.ApplicationStatusRequest;
import com.jobportal.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {
    private ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/jobs/{jobId}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<ApplicationResponse> applyForJob(@PathVariable Long jobId, @AuthenticationPrincipal UserDetails userDetails) {
        ApplicationResponse response = applicationService.applyForJob(jobId, userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }
    @GetMapping("/my")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(applicationService.getMyApplications(userDetails.getUsername()));
    }
    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<List<ApplicationDetailsResponse>> getJobApplications(@PathVariable Long jobId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(applicationService.getJobApplications(jobId, userDetails));
    }
    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApplicationDetailsResponse> updateStatus(@PathVariable Long applicationId,
                                                                   @Valid @RequestBody ApplicationStatusRequest request,
                                                                   @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(applicationService.updateApplicationStatus(applicationId, request.status(), userDetails));
    }
}