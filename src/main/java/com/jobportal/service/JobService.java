package com.jobportal.service;
import com.jobportal.specification.JobSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.exception.JobNotFoundException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
@Transactional(readOnly = true)
public class JobService {
    private static final Logger log = LoggerFactory.getLogger(JobService.class);
    private JobRepository jobRepository;
    private UserRepository userRepository;
    public JobService(JobRepository jobRepository,
                      UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public JobResponse createJob(JobRequest request, String recruiterEmail) {
        log.info("Creating a new job");
        User recruiter = userRepository.findByEmail(recruiterEmail)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Recruiter not found"));

        Job job = new Job();

        job.setTitle(request.title());
        job.setCompany(request.company());
        job.setLocation(request.location());
        job.setDescription(request.description());
        job.setSalary(request.salary());
        job.setRecruiter(recruiter);

        Job savedJob = jobRepository.save(job);

        return mapToResponse(savedJob);
    }

    public List<JobResponse> getAllJobs() {

        return jobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public JobResponse getJobById(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->{
                        log.warn("Job not found: {}", id);
                       return new JobNotFoundException("Job not found with ID: " + id);
                });


        return mapToResponse(job);

    }
    private JobResponse mapToResponse(Job job) {

        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getDescription(),
                job.getSalary(),
                job.getCreatedAt(),
                job.getRecruiter().getName()
        );
    }

    @Transactional
    public void reserveVacancy(Long jobId) {

        Job job = jobRepository.findByIdForUpdate(jobId).orElseThrow(() -> new RuntimeException("Job not found"));

        if (job.getVacancies() <= 0) {
            throw new RuntimeException("No vacancies available");
        }

        job.setVacancies(job.getVacancies() - 1);
    }

    private Job getJobAndCheckOwnership(Long id, UserDetails userDetails){
        Job job =jobRepository.findById(id).orElseThrow(()->new JobNotFoundException("Job not found with ID: " + id));

        boolean isAdmin=userDetails.getAuthorities().stream()
                .anyMatch(authority->authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwner= job.getRecruiter().getEmail().equals(userDetails.getUsername());

        if(!isAdmin && !isOwner){
              throw new AccessDeniedException("You are not allowed to modify this job");
        }
        return job;
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request, UserDetails userDetails) {
        Job job = getJobAndCheckOwnership(id, userDetails);
        job.setTitle(request.title());
        job.setCompany(request.company());
        job.setLocation(request.location());
        job.setDescription(request.description());
        job.setSalary(request.salary());
        Job updatedJob = jobRepository.save(job);
        return mapToResponse(updatedJob);
    }

    @Transactional
    public JobResponse deleteJob(Long id, UserDetails userDetails) {
        Job job = getJobAndCheckOwnership(id, userDetails);
        jobRepository.delete(job);
        return null;
    }

    public Page<JobResponse> searchJobs(String keyword, String location, BigDecimal minSalary,
                                        BigDecimal maxSalary, Pageable pageable) {

        if (minSalary != null && maxSalary != null && minSalary.compareTo(maxSalary) > 0) {
            throw new IllegalArgumentException("Minimum salary cannot exceed maximum salary");
        }

        Specification<Job> specification = JobSpecification.filterJobs(keyword, location, minSalary, maxSalary);

        return jobRepository.findAll(specification, pageable)
                .map(this::mapToResponse);
    }
}
