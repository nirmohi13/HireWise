package com.hirewise.service;

import java.util.List;

import com.hirewise.dto.ApplicationResponse;
import com.hirewise.entity.ApplicationStatus;

public interface ApplicationService {

    ApplicationResponse applyForJob(Long jobId, Long candidateUserId);

    List<ApplicationResponse> getCandidateApplications(Long candidateUserId);

    List<ApplicationResponse> getJobApplications(
        Long jobId,
        String recruiterEmail
);

    ApplicationResponse updateApplicationStatus(
            Long applicationId,
            ApplicationStatus status,
            String recruiterEmail
    );
}