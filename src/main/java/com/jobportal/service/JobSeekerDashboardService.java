package com.jobportal.service;

import com.jobportal.dto.JobSeekerApplicationStatsResponse;
import com.jobportal.dto.JobSeekerDashboardResponse;
import com.jobportal.dto.JobSeekerRecentApplicationResponse;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class JobSeekerDashboardService {

    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    public JobSeekerDashboardService(
            UserRepository userRepository,
            ApplicationRepository applicationRepository) {

        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    private User getJobSeeker(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new AccessDeniedException(
                    "Job seeker access required");
        }

        return user;
    }

    public JobSeekerDashboardResponse getSummary(String email) {

        User user = getJobSeeker(email);
        Long userId = user.getId();

        long total = applicationRepository
                .countByApplicantId(userId);

        long applied = applicationRepository
                .countByApplicantIdAndStatus(
                        userId, ApplicationStatus.APPLIED);

        long underReview = applicationRepository
                .countByApplicantIdAndStatus(
                        userId, ApplicationStatus.UNDER_REVIEW);

        long shortlisted = applicationRepository
                .countByApplicantIdAndStatus(
                        userId, ApplicationStatus.SHORTLISTED);

        long rejected = applicationRepository
                .countByApplicantIdAndStatus(
                        userId, ApplicationStatus.REJECTED);

        return new JobSeekerDashboardResponse(
                total,
                applied,
                underReview,
                shortlisted,
                rejected
        );
    }

    public List<JobSeekerApplicationStatsResponse> getApplicationStats(
            String email) {

        User user = getJobSeeker(email);

        return Arrays.stream(ApplicationStatus.values()).map(status ->
                        new JobSeekerApplicationStatsResponse(status, applicationRepository.
                                countByApplicantIdAndStatus(user.getId(), status))).toList();
    }

    public List<JobSeekerRecentApplicationResponse>
    getRecentApplications(String email) {

        User user = getJobSeeker(email);

        return applicationRepository.findByApplicantIdOrderByAppliedAtDesc(user.getId())
                .stream().limit(10).map(application ->
                        new JobSeekerRecentApplicationResponse(
                                application.getId(),
                                application.getJob().getId(),
                                application.getJob().getTitle(),
                                application.getJob().getCompany(),
                                application.getJob().getLocation(),
                                application.getStatus(),
                                application.getAppliedAt())).toList();
    }

    public Page<JobSeekerRecentApplicationResponse>
    getMyApplications(String email, Pageable pageable) {

        User user = getJobSeeker(email);

        return applicationRepository
                .findByApplicantId(user.getId(), pageable)
                .map(application ->
                        new JobSeekerRecentApplicationResponse(
                                application.getId(),
                                application.getJob().getId(),
                                application.getJob().getTitle(),
                                application.getJob().getCompany(),
                                application.getJob().getLocation(),
                                application.getStatus(),
                                application.getAppliedAt()));
    }
}