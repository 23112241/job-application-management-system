package com.jobportal.entity;

import com.jobportal.enums.ApplicationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="applications",uniqueConstraints = {@UniqueConstraint(name = "uk_user_job", columnNames = {"user_id", "job_id"})})
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private User applicant;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="job_id",nullable = false)
    private Job job;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="resume_id")
    private Resume resume;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private LocalDateTime appliedAt;

    @PrePersist
    public void onCreate() {
        this.appliedAt = LocalDateTime.now();
        if(status==null){
            status=ApplicationStatus.APPLIED;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getApplicant() { return applicant; }
    public void setApplicant(User applicant) { this.applicant = applicant; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }

    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }
}
