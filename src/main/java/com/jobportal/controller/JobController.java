package com.jobportal.controller;

import com.jobportal.common.ApiResponse;
import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Jobs", description = "Job management APIs")
@RestController
@RequestMapping("/api/v1/jobs")
@Validated
@Tag(name = "Jobs", description = "Job management APIs")
public class JobController {
    private JobService jobService;
    public JobController(JobService jobService) {
        this.jobService = jobService;
    }
    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(@Valid @RequestBody JobRequest request,
                                                              @AuthenticationPrincipal UserDetails userDetails) {
        JobResponse response = jobService.createJob(request, userDetails.getUsername());
        ApiResponse<JobResponse> apiResponse = ApiResponse.success("Job created successfully", response);

        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping
    public ResponseEntity<Page<JobResponse>> searchJobs(@RequestParam(required = false) String keyword,
                                                        @RequestParam(required = false) String location,
                                                        @RequestParam(required = false) BigDecimal minSalary,
                                                        @RequestParam(required = false) BigDecimal maxSalary,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size,
                                                        @RequestParam(defaultValue = "createdAt") String sortBy,
                                                        @RequestParam(defaultValue = "desc") String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination values");
        }

        if (!List.of("createdAt", "salary", "title", "company")
                .contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

        Page<JobResponse> jobs = jobService.searchJobs(keyword, location, minSalary, maxSalary, pageable);

        return ResponseEntity.ok(jobs);
    }


    @Operation(
            summary = "Get job by ID",
            description = "Fetch job details using job ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponse>> getJobById(@PathVariable Long id) {
        JobResponse job = jobService.getJobById(id);

        ApiResponse<JobResponse> response = ApiResponse.success("Job fetched successfully", job);

        return ResponseEntity.ok(response);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<JobResponse> updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        JobResponse response=jobService.updateJob(id,request,userDetails);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {

        jobService.deleteJob(id, userDetails);
        return ResponseEntity.noContent().build();
    }
}
