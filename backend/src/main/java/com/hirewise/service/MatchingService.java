package com.hirewise.service;

import java.util.List;

import com.hirewise.dto.MatchResponse;

public interface MatchingService {

    List<MatchResponse> findMatchingCandidates(
        Long jobId,
        String recruiterEmail
);

}