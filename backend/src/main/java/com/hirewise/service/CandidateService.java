package com.hirewise.service;

import java.util.List;

import com.hirewise.entity.CandidateProfile;
import com.hirewise.entity.Skill;

public interface CandidateService {

    CandidateProfile getCandidateProfile(Long userId);

    CandidateProfile updateCandidateProfile(
            Long userId,
            CandidateProfile profile
    );

    List<Skill> getCandidateSkills(Long userId);

    Skill addSkill(Long userId, Skill skill);

    void deleteSkill(Long skillId, Long userId);
}