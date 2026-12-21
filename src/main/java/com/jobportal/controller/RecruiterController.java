package com.jobportal.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/recruiter")
public class RecruiterController {
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('RECRUITER')")
    public String recruiterDashboard() {
        return "Welcome Recruiter! You can manage job postings.";
    }
}
