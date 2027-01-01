
package com.hirewise.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hirewise.dto.JobRequest;
import com.hirewise.entity.Job;
import com.hirewise.service.JobService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "http://localhost:4200")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Create a new job
    @PostMapping
    public ResponseEntity<Job> createJob(
            @Valid @RequestBody JobRequest request,
            Principal principal) {

        Job job = jobService.createJob(
                request, principal.getName());

        return ResponseEntity.ok(job);
    }

    // Get all active jobs
    @GetMapping
    public ResponseEntity<List<Job>> getAllActiveJobs() {

        return ResponseEntity.ok(
                jobService.getAllActiveJobs());
    }

    // Get jobs posted by the logged-in recruiter
    @GetMapping("/my")
    public ResponseEntity<List<Job>> getRecruiterJobs(
        Principal principal) {
                
      return ResponseEntity.ok(
        jobService.getRecruiterJobs(principal.getName()));
}

    // Search jobs by keyword and location
    @GetMapping("/search")
    public ResponseEntity<List<Job>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location) {

        return ResponseEntity.ok(
                jobService.searchJobs(keyword, location));
    }

    // Get a particular job by ID
    @GetMapping("/{jobId}")
    public ResponseEntity<Job> getJobById(
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.getJobById(jobId));
    }

    // Update a job
    @PutMapping("/{jobId}")
    public ResponseEntity<Job> updateJob(
            @PathVariable Long jobId,
            @Valid @RequestBody JobRequest request,
            Principal principal) {

        Job updatedJob = jobService.updateJob(
                jobId, request, principal.getName());

        return ResponseEntity.ok(updatedJob);
    }

    // Deactivate a job
    @DeleteMapping("/{jobId}")
    public ResponseEntity<String> deactivateJob(
            @PathVariable Long jobId,
            Principal principal) {

        jobService.deactivateJob(
                jobId, principal.getName());

        return ResponseEntity.ok(
                "Job deactivated successfully.");
    }
}
