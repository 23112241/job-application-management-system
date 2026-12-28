package com.jobportal.dto;

import jakarta.validation.constraints.NotNull;

public record ApplicationRequest(
    @NotNull
    Long jobId,
    @NotNull
    Long resumeId){
}
