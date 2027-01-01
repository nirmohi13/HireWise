package com.hirewise.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirewise.dto.JobRequest;
import com.hirewise.entity.Job;
import com.hirewise.entity.RecruiterProfile;
import com.hirewise.repository.JobRepository;
import com.hirewise.repository.RecruiterProfileRepository;
import com.hirewise.repository.UserRepository;
import com.hirewise.service.JobService;

@Service
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final UserRepository userRepository;

    public JobServiceImpl(
            JobRepository jobRepository,
            RecruiterProfileRepository recruiterProfileRepository,
            UserRepository userRepository) {

        this.jobRepository = jobRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Job createJob(JobRequest request, String recruiterEmail) {

        RecruiterProfile recruiter = getRecruiter(recruiterEmail);

        Job job = new Job();
        job.setRecruiter(recruiter);

        setJobDetails(job, request);
        job.setActive(true);

        return jobRepository.save(job);
    }

    @Override
    public Job updateJob(
            Long jobId,
            JobRequest request,
            String recruiterEmail) {

        Job job = getJobById(jobId);
        verifyOwnership(job, recruiterEmail);

        setJobDetails(job, request);

        return jobRepository.save(job);
    }

    @Override
    @Transactional(readOnly = true)
    public Job getJobById(Long jobId) {

        return jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Job not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Job> getAllActiveJobs() {

        return jobRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Job> getRecruiterJobs(String recruiterEmail) {
        RecruiterProfile recruiter = getRecruiter(recruiterEmail);
        return jobRepository.findByRecruiterId(recruiter.getId());
}

    @Override
    @Transactional(readOnly = true)
    public List<Job> searchJobs(String keyword, String location) {

        String searchKeyword = keyword == null
                ? "" : keyword.trim().toLowerCase(Locale.ROOT);

        String searchLocation = location == null
                ? "" : location.trim().toLowerCase(Locale.ROOT);

        return jobRepository.findByActiveTrue()
                .stream()
                .filter(job ->
                        searchKeyword.isEmpty()
                        || job.getTitle().toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)
                        || job.getDescription().toLowerCase(Locale.ROOT)
                                .contains(searchKeyword)
                )
                .filter(job ->
                        searchLocation.isEmpty()
                        || job.getLocation().toLowerCase(Locale.ROOT)
                                .contains(searchLocation)
                )
                .toList();
    }

    @Override
    public void deactivateJob(Long jobId, String recruiterEmail) {

        Job job = getJobById(jobId);
        verifyOwnership(job, recruiterEmail);

        job.setActive(false);
        jobRepository.save(job);
    }

    private RecruiterProfile getRecruiter(String email) {

        var user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        return recruiterProfileRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Recruiter profile not found."));
    }

    private void verifyOwnership(Job job, String email) {

        if (!job.getRecruiter().getUser().getEmail().equalsIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "You are not authorised to manage this job.");
        }
    }

    private void setJobDetails(Job job, JobRequest request) {

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setOpenings(request.getOpenings());
    }
}