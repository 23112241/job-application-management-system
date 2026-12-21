package com.jobportal.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record JobResponse(
        Long id,
        String title,
        String company,
        String location,
        String description,
        BigDecimal salary,
        LocalDateTime createdAt,
        String recruiterName
) {

}
