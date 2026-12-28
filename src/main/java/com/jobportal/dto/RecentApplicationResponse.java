package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record RecentApplicationResponse(
        Long applicationId,
        String applicantName,
        String applicantEmail,
        String jobTitle,
        ApplicationStatus status,
        LocalDateTime appliedAt
) {}