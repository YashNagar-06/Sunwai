package com.sunwai.triage;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Rule-based severity scorer using keyword matching.
 * ADVISORY ONLY — never auto-closes or hides complaints.
 * Replace with a trained model by implementing TriageScorer.
 */
@Service
public class RuleBasedTriageScorer implements TriageScorer {

    private static final List<String> CRITICAL_EN = List.of(
            "weapon", "knife", "rod", "gun", "assault", "unconscious",
            "hospitalised", "hospital", "suicide", "kill", "murder",
            "gang", "repeated", "multiple", "stripped", "naked"
    );
    private static final List<String> CRITICAL_HI = List.of(
            "हथियार", "चाकू", "मारपीट", "बेहोश", "अस्पताल",
            "आत्महत्या", "मारना", "नंगा", "बार बार"
    );
    private static final List<String> HIGH_EN = List.of(
            "beaten", "punched", "kicked", "threatened", "blackmail",
            "forced", "alcohol", "drug", "locked", "confined", "strip"
    );
    private static final List<String> HIGH_HI = List.of(
            "मारा", "धमकी", "जबरदस्ती", "शराब", "बंद", "डराया"
    );
    private static final List<String> MEDIUM_EN = List.of(
            "ragging", "humiliated", "embarrassed", "mocked",
            "isolated", "teased", "abused", "insulted"
    );
    private static final List<String> LOW_EN = List.of(
            "uncomfortable", "minor", "once", "single", "small"
    );

    @Override
    public TriageResult score(String description, String category) {
        if (description == null) return new TriageResult(SeverityLevel.LOW, "No description provided");

        String lower = description.toLowerCase();

        // Physical violence category gets a severity boost
        boolean physicalViolence = "Physical violence".equalsIgnoreCase(category);

        // Check CRITICAL
        for (String kw : CRITICAL_EN) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.CRITICAL, "Keyword match: " + kw);
        }
        for (String kw : CRITICAL_HI) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.CRITICAL, "Keyword match (HI): " + kw);
        }

        // Check HIGH
        for (String kw : HIGH_EN) {
            if (lower.contains(kw)) {
                SeverityLevel level = physicalViolence ? SeverityLevel.CRITICAL : SeverityLevel.HIGH;
                return new TriageResult(level, "Keyword match: " + kw);
            }
        }
        for (String kw : HIGH_HI) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.HIGH, "Keyword match (HI): " + kw);
        }

        // Check MEDIUM
        for (String kw : MEDIUM_EN) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.MEDIUM, "Keyword match: " + kw);
        }

        // Check LOW
        for (String kw : LOW_EN) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.LOW, "Keyword match: " + kw);
        }

        return new TriageResult(SeverityLevel.LOW, "No high-risk indicators detected");
    }
}
