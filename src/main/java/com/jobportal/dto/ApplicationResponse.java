package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationResponse(Long applicationId, Long jobId, String jobTitle, String company,
                                  ApplicationStatus status, LocalDateTime appliedAt) {

}
