
package com.hirewise.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirewise.entity.Application;
import com.hirewise.entity.ApplicationStatus;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    List<Application> findByCandidateId(Long candidateId);

    List<Application> findByJobId(Long jobId);

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    List<Application> findByCandidateIdAndStatus(
            Long candidateId, ApplicationStatus status);
}
