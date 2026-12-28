package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;

public record ApplicationStatusStatsResponse(
        ApplicationStatus status,
        long count
) {}