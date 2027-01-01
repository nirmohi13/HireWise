package com.hirewise.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirewise.entity.CandidateProfile;
import com.hirewise.entity.Skill;
import com.hirewise.repository.CandidateProfileRepository;
import com.hirewise.repository.SkillRepository;
import com.hirewise.service.CandidateService;

@Service
@Transactional
public class CandidateServiceImpl implements CandidateService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final SkillRepository skillRepository;

    public CandidateServiceImpl(
            CandidateProfileRepository candidateProfileRepository,
            SkillRepository skillRepository) {

        this.candidateProfileRepository = candidateProfileRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateProfile getCandidateProfile(Long userId) {

        return candidateProfileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Candidate profile not found."));
    }

    @Override
    public CandidateProfile updateCandidateProfile(
            Long userId,
            CandidateProfile profile) {

        CandidateProfile existingProfile = getCandidateProfile(userId);

        existingProfile.setHeadline(profile.getHeadline());
        existingProfile.setPhone(profile.getPhone());
        existingProfile.setLocation(profile.getLocation());
        existingProfile.setEducation(profile.getEducation());
        existingProfile.setExperienceYears(profile.getExperienceYears());
        existingProfile.setResumeUrl(profile.getResumeUrl());
        existingProfile.setSummary(profile.getSummary());

        return candidateProfileRepository.save(existingProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> getCandidateSkills(Long userId) {

        CandidateProfile candidate = getCandidateProfile(userId);

        return skillRepository.findByCandidateId(candidate.getId());
    }

    @Override
    public Skill addSkill(Long userId, Skill skill) {

        CandidateProfile candidate = getCandidateProfile(userId);

        skill.setCandidate(candidate);

        return skillRepository.save(skill);
    }

    @Override
    public void deleteSkill(Long skillId, Long userId) {

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Skill not found."));

        Long ownerId = skill.getCandidate()
                .getUser()
                .getId();

        if (!ownerId.equals(userId)) {
            throw new IllegalArgumentException(
                    "You are not authorised to delete this skill.");
        }

        skillRepository.delete(skill);
    }
}