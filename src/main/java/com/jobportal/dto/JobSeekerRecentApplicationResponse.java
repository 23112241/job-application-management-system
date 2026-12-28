package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record JobSeekerRecentApplicationResponse(
        Long applicationId,
        Long jobId,
        String jobTitle,
        String company,
        String location,
        ApplicationStatus status,
        LocalDateTime appliedAt
) {}