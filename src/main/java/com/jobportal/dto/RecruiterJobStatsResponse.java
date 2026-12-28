package com.jobportal.dto;

public record RecruiterJobStatsResponse(
        Long jobId,
        String jobTitle,
        String company,
        long totalApplications
) {}