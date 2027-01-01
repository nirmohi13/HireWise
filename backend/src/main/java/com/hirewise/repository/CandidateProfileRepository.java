
package com.hirewise.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirewise.entity.CandidateProfile;

public interface CandidateProfileRepository
        extends JpaRepository<CandidateProfile, Long> {

    Optional<CandidateProfile> findByUserId(Long userId);
}
