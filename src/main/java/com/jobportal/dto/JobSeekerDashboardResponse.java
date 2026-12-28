package com.jobportal.dto;

public record JobSeekerDashboardResponse(
        long totalApplications,
        long applied,
        long underReview,
        long shortlisted,
        long rejected
) {}