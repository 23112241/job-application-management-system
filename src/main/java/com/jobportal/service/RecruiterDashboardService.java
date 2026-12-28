package com.jobportal.service;

import com.jobportal.dto.ApplicationStatusStatsResponse;
import com.jobportal.dto.RecentApplicationResponse;
import com.jobportal.dto.RecruiterDashboardResponse;
import com.jobportal.dto.RecruiterJobStatsResponse;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class RecruiterDashboardService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public RecruiterDashboardService(UserRepository userRepository, JobRepository jobRepository,
            ApplicationRepository applicationRepository) {

        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    private User getRecruiter(String email) {

        User recruiter = userRepository.findByEmail(email).orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"RECRUITER".equals(recruiter.getRole())) {
            throw new AccessDeniedException("Recruiter access required");
        }
        return recruiter;
    }

    public RecruiterDashboardResponse getSummary(String email) {

        User recruiter = getRecruiter(email);
        Long recruiterId = recruiter.getId();

        long totalJobs = jobRepository.countByRecruiterId(recruiterId);

        long totalApplications = applicationRepository.countByJobRecruiterId(recruiterId);

        long applied = applicationRepository.countByJobRecruiterIdAndStatus(
                recruiterId, ApplicationStatus.APPLIED);

        long underReview = applicationRepository.countByJobRecruiterIdAndStatus(
                recruiterId, ApplicationStatus.UNDER_REVIEW);

        long shortlisted = applicationRepository.countByJobRecruiterIdAndStatus(
                recruiterId, ApplicationStatus.SHORTLISTED);

        long rejected = applicationRepository.countByJobRecruiterIdAndStatus(
                recruiterId, ApplicationStatus.REJECTED);

        return new RecruiterDashboardResponse(totalJobs, totalApplications, applied, underReview,
                shortlisted, rejected);
    }

    public List<ApplicationStatusStatsResponse> getApplicationStats(String email) {

        User recruiter = getRecruiter(email);

        return Arrays.stream(ApplicationStatus.values()).map(status ->
                        new ApplicationStatusStatsResponse(status, applicationRepository
                                        .countByJobRecruiterIdAndStatus(recruiter.getId(), status))).toList();
    }

    public List<RecentApplicationResponse> getRecentApplications(String email) {

        User recruiter = getRecruiter(email);

        return applicationRepository.findByJobRecruiterIdOrderByAppliedAtDesc(
                        recruiter.getId()).stream().limit(10)
                .map(application ->
                        new RecentApplicationResponse(
                                application.getId(),
                                application.getApplicant().getName(),
                                application.getApplicant().getEmail(),
                                application.getJob().getTitle(),
                                application.getStatus(),
                                application.getAppliedAt())).toList();
    }

    public List<RecruiterJobStatsResponse> getJobStats(String email) {

        User recruiter = getRecruiter(email);

        return jobRepository.findByRecruiterId(recruiter.getId()).stream()
                .map(job -> new RecruiterJobStatsResponse(job.getId(), job.getTitle(), job.getCompany(),
                                applicationRepository.countByJobId(job.getId()))).toList();
    }
}