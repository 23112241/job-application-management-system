package com.jobportal.service;

import com.jobportal.dto.ApplicationDetailsResponse;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.exception.ApplicationNotFoundException;
import com.jobportal.exception.DuplicateApplicationException;
import com.jobportal.exception.JobNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.AccessDeniedException;
import java.util.List;

@Service
public class ApplicationService {
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    public ApplicationService(UserRepository userRepository, ApplicationRepository applicationRepository,
                              JobRepository jobRepository) {
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public ApplicationResponse applyForJob(Long jobId,String appplicant_email) {
        User applicant = userRepository.findByEmail(appplicant_email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Job job = jobRepository.findById(jobId).orElseThrow(() -> new UsernameNotFoundException("Job not found"));

        if (!"JOB_SEEKER".equals(applicant.getRole())) {
            throw new org.springframework.security.access.AccessDeniedException("Only job seekers can apply for jobs");
        }

        boolean alreadyApplied = applicationRepository.existsByApplicantIdAndJobId(applicant.getId(), job.getId());

        if (alreadyApplied) {
            throw new DuplicateApplicationException("You have already applied for this job");
        }

        Application application = new Application();
        application.setApplicant(applicant);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);
        Application saved = applicationRepository.save(application);
        return mapToResponse(saved);
    }
    private ApplicationResponse mapToResponse(Application application) {
            return new ApplicationResponse(application.getId(), application.getJob().getId(), application.getJob().getTitle(),
                    application.getJob().getCompany(), application.getStatus(), application.getAppliedAt());
        }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(String applicantEmail) {

        User applicant = userRepository.findByEmail(applicantEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return applicationRepository.findByApplicantId(applicant.getId())
                .stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationDetailsResponse> getJobApplications(Long jobId, UserDetails userDetails) {

        Job job = jobRepository.findById(jobId).orElseThrow(() -> new JobNotFoundException("Job not found"));

        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = job.getRecruiter().getEmail().equals(userDetails.getUsername());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You cannot view applications for this job");
        }

        return applicationRepository.findByJobId(jobId)
                .stream().map(this::mapToDetailsResponse).toList();
    }
    @Transactional
    public ApplicationDetailsResponse updateApplicationStatus(Long applicationId, ApplicationStatus newStatus, UserDetails userDetails) {

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found"));

        Job job = application.getJob();

        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(
                a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner = job.getRecruiter().getEmail().equals(userDetails.getUsername());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You cannot update this application");
        }

        application.setStatus(newStatus);

        Application updated = applicationRepository.save(application);

        return mapToDetailsResponse(updated);
    }
    private ApplicationDetailsResponse mapToDetailsResponse(Application application) {

        return new ApplicationDetailsResponse(application.getId(), application.getJob().getId(), application.getJob().getTitle(),
                application.getApplicant().getId(), application.getApplicant().getName(), application.getApplicant().getEmail(),
                application.getStatus(), application.getAppliedAt());
    }

}
