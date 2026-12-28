package com.jobportal.repository;

import com.jobportal.entity.Application;
import com.jobportal.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByApplicantIdAndJobId(Long applicantId, Long jobId);

    List<Application> findByApplicantId(Long applicantId);

    List<Application> findByJobId(Long jobId);

    Optional<Application> findByIdAndApplicantId(Long applicationId, Long applicantId);

    long countByJobRecruiterId(Long recruiterId);
    long countByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status);

    List<Application> findByJobRecruiterIdOrderByAppliedAtDesc(Long recruiterId);

    long countByJobId(Long jobId);
    long countByApplicantId(Long applicantId);

    long countByApplicantIdAndStatus(Long applicantId, ApplicationStatus status);

    List<Application> findByApplicantIdOrderByAppliedAtDesc(Long applicantId);

    Page<Application> findByApplicantId(Long applicantId, Pageable pageable);
}
