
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
import org.springframework.web.bind.annotation.RestController;

import com.hirewise.entity.CandidateProfile;
import com.hirewise.entity.Skill;
import com.hirewise.repository.UserRepository;
import com.hirewise.service.CandidateService;

@RestController
@RequestMapping("/api/candidates")
@CrossOrigin(origins = "http://localhost:4200")
public class CandidateController {

    private final CandidateService candidateService;
    private final UserRepository userRepository;

    public CandidateController(
            CandidateService candidateService,
            UserRepository userRepository) {

        this.candidateService = candidateService;
        this.userRepository = userRepository;
    }

    // View candidate profile
    @GetMapping("/profile")
    public ResponseEntity<CandidateProfile> getProfile(
            Principal principal) {

        Long userId = getUserId(principal.getName());

        return ResponseEntity.ok(
                candidateService.getCandidateProfile(userId));
    }

    // Update candidate profile
    @PutMapping("/profile")
    public ResponseEntity<CandidateProfile> updateProfile(
            @RequestBody CandidateProfile profile,
            Principal principal) {

        Long userId = getUserId(principal.getName());

        return ResponseEntity.ok(
                candidateService.updateCandidateProfile(
                        userId, profile));
    }

    // View candidate skills
    @GetMapping("/skills")
    public ResponseEntity<List<Skill>> getSkills(
            Principal principal) {

        Long userId = getUserId(principal.getName());

        return ResponseEntity.ok(
                candidateService.getCandidateSkills(userId));
    }

    // Add a skill
    @PostMapping("/skills")
    public ResponseEntity<Skill> addSkill(
            @RequestBody Skill skill,
            Principal principal) {

        Long userId = getUserId(principal.getName());

        return ResponseEntity.ok(
                candidateService.addSkill(userId, skill));
    }

    // Delete a skill
    @DeleteMapping("/skills/{skillId}")
    public ResponseEntity<String> deleteSkill(
            @PathVariable Long skillId,
            Principal principal) {

        Long userId = getUserId(principal.getName());

        candidateService.deleteSkill(skillId, userId);

        return ResponseEntity.ok(
                "Skill deleted successfully.");
    }

    private Long getUserId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"))
                .getId();
    }
}
