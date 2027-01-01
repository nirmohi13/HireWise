
package com.hirewise.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hirewise.dto.MatchResponse;
import com.hirewise.entity.CandidateProfile;
import com.hirewise.entity.Job;
import com.hirewise.entity.Skill;
import com.hirewise.repository.CandidateProfileRepository;
import com.hirewise.repository.JobRepository;
import com.hirewise.repository.SkillRepository;
import com.hirewise.service.MatchingService;

@Service
@Transactional(readOnly = true)
public class MatchingServiceImpl implements MatchingService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;

    private static final Set<String> STOP_WORDS = Set.of(
        "the", "is", "and", "or", "a", "an", "to", "of",
        "in", "for", "with", "on", "at", "by", "from",
        "this", "that", "are", "be", "as", "it", "will",
        "have", "has", "should", "can", "must"
    );

    public MatchingServiceImpl(
            CandidateProfileRepository candidateProfileRepository,
            JobRepository jobRepository,
            SkillRepository skillRepository) {

        this.candidateProfileRepository = candidateProfileRepository;
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
    }

    @Override
public List<MatchResponse> findMatchingCandidates(
        Long jobId,
        String recruiterEmail) {

        Job job = jobRepository.findById(jobId)
    .orElseThrow(() ->
        new IllegalArgumentException("Job not found."));

String ownerEmail = job.getRecruiter()
    .getUser()
    .getEmail();

if (!ownerEmail.equalsIgnoreCase(recruiterEmail)) {
    throw new IllegalArgumentException(
        "You are not authorised to view matching results for this job.");
}

        String jobText = buildJobText(job);

        List<CandidateProfile> candidates =
            candidateProfileRepository.findAll();

        List<String> documents = new ArrayList<>();
        documents.add(jobText);

        Map<Long, String> candidateDocuments = new HashMap<>();

        for (CandidateProfile candidate : candidates) {

            List<Skill> skills =
                skillRepository.findByCandidateId(candidate.getId());

            String candidateText = buildCandidateText(candidate, skills);

            candidateDocuments.put(candidate.getId(), candidateText);
            documents.add(candidateText);
        }

        List<MatchResponse> results = new ArrayList<>();

        for (CandidateProfile candidate : candidates) {

            String candidateText =
                candidateDocuments.get(candidate.getId());

            double score = calculateSimilarity(
                jobText,
                candidateText,
                documents
            );

            MatchResponse response = new MatchResponse();

            response.setCandidateId(candidate.getId());
            response.setCandidateName(
                candidate.getUser().getFullName()
            );
            response.setCandidateEmail(
                candidate.getUser().getEmail()
            );
            response.setJobId(job.getId());
            response.setJobTitle(job.getTitle());
            response.setMatchPercentage(
                Math.round(score * 100.0) / 100.0
            );

            results.add(response);
        }

        results.sort(
            Comparator.comparing(
                MatchResponse::getMatchPercentage,
                Comparator.reverseOrder()
            )
        );

        return results;
    }

    private String buildJobText(Job job) {

        return safe(job.getTitle()) + " "
            + safe(job.getDescription()) + " "
            + safe(job.getRequirements());
    }

    private String buildCandidateText(
            CandidateProfile candidate,
            List<Skill> skills) {

        StringBuilder text = new StringBuilder();

        text.append(safe(candidate.getHeadline())).append(" ");
        text.append(safe(candidate.getSummary())).append(" ");
        text.append(safe(candidate.getEducation())).append(" ");

        for (Skill skill : skills) {
            text.append(safe(skill.getSkillName())).append(" ");
            text.append(safe(skill.getProficiencyLevel())).append(" ");
        }

        return text.toString();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private List<String> tokenize(String text) {

        return Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
            .filter(word -> !word.isBlank())
            .filter(word -> !STOP_WORDS.contains(word))
            .collect(Collectors.toList());
    }

    private double calculateSimilarity(
            String jobText,
            String candidateText,
            List<String> documents) {

        List<String> jobWords = tokenize(jobText);
        List<String> candidateWords = tokenize(candidateText);

        if (jobWords.isEmpty() || candidateWords.isEmpty()) {
            return 0.0;
        }

        Map<String, Double> jobVector =
            calculateTfIdf(jobWords, documents);

        Map<String, Double> candidateVector =
            calculateTfIdf(candidateWords, documents);

        return cosineSimilarity(jobVector, candidateVector) * 100.0;
    }

    private Map<String, Double> calculateTfIdf(
            List<String> words,
            List<String> documents) {

        Map<String, Integer> termFrequency = new HashMap<>();

        for (String word : words) {
            termFrequency.put(
                word,
                termFrequency.getOrDefault(word, 0) + 1
            );
        }

        Map<String, Double> vector = new HashMap<>();

        for (String word : termFrequency.keySet()) {

            int frequency = termFrequency.get(word);

            long documentFrequency = documents.stream()
                .filter(document ->
                    tokenize(document).contains(word))
                .count();

            double tf = (double) frequency / words.size();

            double idf = Math.log(
                (documents.size() + 1.0)
                / (documentFrequency + 1.0)
            ) + 1.0;

            vector.put(word, tf * idf);
        }

        return vector;
    }

    private double cosineSimilarity(
            Map<String, Double> vectorA,
            Map<String, Double> vectorB) {

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (String word : vectorA.keySet()) {

            double valueA = vectorA.get(word);
            double valueB = vectorB.getOrDefault(word, 0.0);

            dotProduct += valueA * valueB;
            magnitudeA += valueA * valueA;
        }

        for (double value : vectorB.values()) {
            magnitudeB += value * value;
        }

        if (magnitudeA == 0.0 || magnitudeB == 0.0) {
            return 0.0;
        }

        return dotProduct /
            (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }
}
