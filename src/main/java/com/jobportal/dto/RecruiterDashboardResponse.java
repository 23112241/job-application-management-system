package com.jobportal.dto;

public record RecruiterDashboardResponse(
        long totalJobs,
        long totalApplications,
        long applied,
        long underReview,
        long shortlisted,
        long rejected
) {}