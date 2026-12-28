package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationDetailsResponse(Long applicationId, Long jobId, String jobTitle, Long applicantId,
                                         String applicantName, String applicantEmail, ApplicationStatus status,
                                         Long resumeId, String resumeFileName, LocalDateTime appliedAt) {

}
