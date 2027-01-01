package com.hirewise.service;

import java.util.List;

import com.hirewise.dto.JobRequest;
import com.hirewise.entity.Job;

public interface JobService {

    Job createJob(JobRequest request, String recruiterEmail);

    Job updateJob(Long jobId, JobRequest request, String recruiterEmail);

    Job getJobById(Long jobId);

    List<Job> getAllActiveJobs();

    List<Job> getRecruiterJobs(String recruiterEmail);
    
    List<Job> searchJobs(String keyword, String location);

    void deactivateJob(Long jobId, String recruiterEmail);
}