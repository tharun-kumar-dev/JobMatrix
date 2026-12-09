package com.jobmatrix.service;

import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Calculates how well a candidate's skills match a job's required skills.
 *
 * <p>The algorithm is intentionally simple:
 * <ul>
 *   <li>Splits both skill lists on commas, normalizes to lowercase, strips spaces.</li>
 *   <li>Computes: (matched skills / total required skills) * 100.</li>
 *   <li>Clamps the result between 10 and 100 so a candidate with zero matching
 *       skills still gets a non-zero floor (avoids cold-start rejection).</li>
 *   <li>Defaults to 50% when either side is null/empty - a neutral score.</li>
 * </ul>
 *
 * <p>This is a keyword-matching heuristic, not a semantic matcher. For a
 * production system you would want TF-IDF or embeddings, but this keeps the
 * dependency footprint small and the behavior predictable for testing.
 */
@Service
public class MatchingService {

    public double calculateMatchScore(String candidateSkillsStr, String jobSkillsStr) {
        if (candidateSkillsStr == null || jobSkillsStr == null || jobSkillsStr.trim().isEmpty()) {
            return 50.0; // default score
        }

        Set<String> candidateSkills = new HashSet<>(Arrays.asList(
                candidateSkillsStr.toLowerCase().replace(" ", "").split(",")
        ));
        Set<String> jobSkills = new HashSet<>(Arrays.asList(
                jobSkillsStr.toLowerCase().replace(" ", "").split(",")
        ));

        if (jobSkills.isEmpty()) {
            return 100.0;
        }

        long matchedCount = jobSkills.stream()
                .filter(candidateSkills::contains)
                .count();

        double score = ((double) matchedCount / jobSkills.size()) * 100.0;
        return Math.min(Math.max(score, 10.0), 100.0);
    }
}