
package com.hirewise.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hirewise.dto.ApplicationResponse;
import com.hirewise.entity.ApplicationStatus;
import com.hirewise.repository.UserRepository;
import com.hirewise.service.ApplicationService;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:4200")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    public ApplicationController(
            ApplicationService applicationService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    // Candidate applies for a job
    @PostMapping("/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> applyForJob(
            @PathVariable Long jobId,
            Principal principal) {

        Long userId = getUserId(principal.getName());

        return ResponseEntity.ok(
                applicationService.applyForJob(jobId, userId));
    }

    // Candidate views their applications
    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            Principal principal) {

        Long userId = getUserId(principal.getName());

        return ResponseEntity.ok(
                applicationService.getCandidateApplications(userId));
    }

    // Recruiter views applications for a job
    @GetMapping("/job/{jobId}")
public ResponseEntity<List<ApplicationResponse>> getJobApplications(
        @PathVariable Long jobId,
        Principal principal) {

    return ResponseEntity.ok(
            applicationService.getJobApplications(
                    jobId, principal.getName()));
}

    // Recruiter updates application status
    @PatchMapping("/{applicationId}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long applicationId,
            @RequestParam ApplicationStatus status,
            Principal principal) {

        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(
                        applicationId, status, principal.getName()));
    }

    private Long getUserId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"))
                .getId();
    }
}
