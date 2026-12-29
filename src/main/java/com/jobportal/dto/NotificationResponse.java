package com.jobportal.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String title,
        String message,
        String type,
        boolean isRead,
        LocalDateTime createdAt
) {}