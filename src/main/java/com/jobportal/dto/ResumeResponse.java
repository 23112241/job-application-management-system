package com.jobportal.dto;

import java.time.LocalDateTime;

public record ResumeResponse(Long id,
                             String originalFileName,
                             String fileType,
                             Long fileSize,
                             LocalDateTime uploadedAt) {

}
