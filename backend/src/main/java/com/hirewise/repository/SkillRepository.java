
package com.hirewise.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hirewise.entity.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByCandidateId(Long candidateId);

    List<Skill> findBySkillNameContainingIgnoreCase(String skillName);
}
