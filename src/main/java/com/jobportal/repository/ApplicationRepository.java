package com.jobportal.repository;

import com.jobportal.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByApplicantIdAndJobId(Long applicantId, Long jobId);

    List<Application> findByApplicantId(Long applicantId);

    List<Application> findByJobId(Long jobId);
}
