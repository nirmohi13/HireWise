package com.hirewise.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hirewise.dto.MatchResponse;
import com.hirewise.service.MatchingService;

@RestController
@RequestMapping("/api/matching")
@CrossOrigin(origins = "http://localhost:4200")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    // Find candidates matching a particular recruiter's job
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<MatchResponse>> findMatchingCandidates(
            @PathVariable Long jobId,
            Principal principal) {

        return ResponseEntity.ok(
                matchingService.findMatchingCandidates(
                        jobId, principal.getName()));
    }
}