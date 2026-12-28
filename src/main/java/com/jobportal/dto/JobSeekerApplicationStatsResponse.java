package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;

public record JobSeekerApplicationStatsResponse(
        ApplicationStatus status,
        long count
) {}