package com.jobportal.service;

import com.jobportal.dto.ApplicationDetailsResponse;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.entity.Resume;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.exception.ApplicationNotFoundException;
import com.jobportal.exception.DuplicateApplicationException;
import com.jobportal.exception.JobNotFoundException;
import com.jobportal.exception.ResumeNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.ResumeRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.core.io.Resource;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    public ApplicationService(UserRepository userRepository, ApplicationRepository applicationRepository,
                              JobRepository jobRepository, ResumeRepository resumeRepository,
                              FileStorageService fileStorageService,NotificationService notificationService) {
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
    }

    @Transactional
    public ApplicationResponse applyForJob(
            Long jobId, Long resumeId, String applicantEmail) {

        User applicant = userRepository.findByEmail(applicantEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new ResumeNotFoundException("Resume not found"));

        if (!resume.getUploadedBy().getId().equals(applicant.getId())) {
            throw new AccessDeniedException(
                    "You cannot use another user's resume");
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new JobNotFoundException("Job not found"));

        if (!"JOB_SEEKER".equals(applicant.getRole())) {
            throw new AccessDeniedException(
                    "Only job seekers can apply for jobs");
        }

        boolean alreadyApplied =
                applicationRepository.existsByApplicantIdAndJobId(
                        applicant.getId(), job.getId());

        if (alreadyApplied) {
            throw new DuplicateApplicationException(
                    "You have already applied for this job");
        }

        Application application = new Application();

        application.setApplicant(applicant);
        application.setJob(job);
        application.setResume(resume);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedAt(LocalDateTime.now());

        Application saved = applicationRepository.save(application);

        notificationService.createNotification(
                job.getRecruiter(),
                "New application received",
                applicant.getName() + " applied for " + job.getTitle(),
                "APPLICATION_SUBMITTED"
        );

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

        ApplicationStatus oldStatus = application.getStatus();
        application.setStatus(newStatus);
        Application saved = applicationRepository.save(application);
        if (oldStatus != newStatus) {
            notificationService.createNotification(
                    application.getApplicant(),
                    "Application status updated",
                    "Your application for "
                            + application.getJob().getTitle()
                            + " changed from " + oldStatus
                            + " to " + newStatus,
                    "STATUS_UPDATED");
        }
        return mapToDetailsResponse(updated);
    }

    public Resource downloadApplicantResume(Long applicationId, String recruiterEmail) {

        User recruiter = userRepository.findByEmail(recruiterEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found"));

        boolean isAdmin = recruiter.getRole().equals("ADMIN");

        boolean isOwner = application.getJob().getRecruiter().getId().equals(recruiter.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Access denied");
        }

        if (application.getResume() == null) {
            throw new ResumeNotFoundException("No resume attached to this application");
        }

        return fileStorageService.loadFile(application.getResume().getStoredFileName());
    }
    private ApplicationDetailsResponse mapToDetailsResponse(Application application) {

        return new ApplicationDetailsResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getApplicant().getId(),
                application.getApplicant().getName(),
                application.getApplicant().getEmail(),
                application.getStatus(),
                application.getResume().getId(),
                application.getResume().getOriginalFileName(),
                application.getAppliedAt()
        );
    }

}
