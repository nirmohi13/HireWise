
package com.hirewise.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirewise.dto.ApplicationResponse;
import com.hirewise.entity.Application;
import com.hirewise.entity.ApplicationStatus;
import com.hirewise.entity.CandidateProfile;
import com.hirewise.entity.Job;
import com.hirewise.repository.ApplicationRepository;
import com.hirewise.repository.CandidateProfileRepository;
import com.hirewise.repository.JobRepository;
import com.hirewise.service.ApplicationService;

@Service
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final JobRepository jobRepository;

    public ApplicationServiceImpl(
            ApplicationRepository applicationRepository,
            CandidateProfileRepository candidateProfileRepository,
            JobRepository jobRepository) {

        this.applicationRepository = applicationRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.jobRepository = jobRepository;
    }

    @Override
    public ApplicationResponse applyForJob(
            Long jobId, Long candidateUserId) {

        CandidateProfile candidate =
                getCandidate(candidateUserId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));

        if (!job.isActive()) {
            throw new IllegalArgumentException(
                    "This job is no longer accepting applications.");
        }

        if (applicationRepository.existsByCandidateIdAndJobId(
                candidate.getId(), jobId)) {
            throw new IllegalArgumentException(
                    "You have already applied for this job.");
        }

        Application application = new Application();
        application.setCandidate(candidate);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);

        return convertToResponse(
                applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getCandidateApplications(
            Long candidateUserId) {

        CandidateProfile candidate =
                getCandidate(candidateUserId);

        return applicationRepository.findByCandidateId(candidate.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getJobApplications(
        Long jobId,
        String recruiterEmail) {
                Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                       new IllegalArgumentException("Job not found."));
                       
                String ownerEmail = job.getRecruiter()
                       .getUser()
                       .getEmail();

                if (!ownerEmail.equalsIgnoreCase(recruiterEmail)) {
                        throw new IllegalArgumentException(
                                "You are not authorised to view applications for this job.");
                }

                return applicationRepository.findByJobId(jobId)
                       .stream()
                       .map(this::convertToResponse)
                       .toList();
        }

    @Override
    public ApplicationResponse updateApplicationStatus(
            Long applicationId,
            ApplicationStatus status,
            String recruiterEmail) {

        Application application =
                applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found."));

        String ownerEmail = application.getJob()
                .getRecruiter()
                .getUser()
                .getEmail();

        if (!ownerEmail.equalsIgnoreCase(recruiterEmail)) {
            throw new IllegalArgumentException(
                    "You are not authorised to update this application.");
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Application status cannot be empty.");
        }

        application.setStatus(status);

        return convertToResponse(
                applicationRepository.save(application));
    }

    private CandidateProfile getCandidate(Long userId) {

        return candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate profile not found."));
    }

    private ApplicationResponse convertToResponse(
            Application application) {

        ApplicationResponse response = new ApplicationResponse();

        response.setId(application.getId());
        response.setJobId(application.getJob().getId());
        response.setJobTitle(application.getJob().getTitle());

        response.setCandidateName(
                application.getCandidate().getUser().getFullName());

        response.setStatus(application.getStatus().name());
        response.setAppliedAt(application.getAppliedAt());

        return response;
    }
}
