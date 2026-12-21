package com.jobportal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record JobRequest(
        @NotBlank(message="Job title is required")
     String title,
     @NotBlank(message = "Company name is required")
     String company,
    @NotBlank(message = "Location is required")
    String location,
    @NotBlank(message = "Description is required")
    String description,
    @NotNull(message = "alary is required")
    @DecimalMin(value="0.0",message = "Salary cannot be negative")
    BigDecimal salary){
}
