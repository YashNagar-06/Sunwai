package com.sunwai.triage;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Rule-based severity scorer using keyword matching.
 * ADVISORY ONLY — never auto-closes or hides complaints.
 *
 * IMPORTANT: reason strings must NEVER include matched keywords or any
 * fragment of the complaint text — that would cause sensitive content to
 * appear in TriageResult objects that callers may log or store.
 */
@Service
public class RuleBasedTriageScorer implements TriageScorer {

    private static final List<String> CRITICAL_EN = List.of(
            "weapon", "knife", "rod", "gun", "assault", "unconscious",
            "hospitalised", "hospital", "suicide", "kill", "murder",
            "gang", "repeated", "multiple", "stripped", "naked"
    );
    private static final List<String> CRITICAL_HI = List.of(
            "\u0939\u0925\u093f\u092f\u093e\u0930", "\u091a\u093e\u0915\u0942",
            "\u092e\u093e\u0930\u092a\u0940\u091f", "\u092c\u0947\u0939\u094b\u0936",
            "\u0905\u0938\u094d\u092a\u0924\u093e\u0932",
            "\u0906\u0924\u094d\u092e\u0939\u0924\u094d\u092f\u093e",
            "\u092e\u093e\u0930\u0928\u093e", "\u0928\u0902\u0917\u093e",
            "\u092c\u093e\u0930 \u092c\u093e\u0930"
    );
    private static final List<String> HIGH_EN = List.of(
            "beaten", "punched", "kicked", "threatened", "blackmail",
            "forced", "alcohol", "drug", "locked", "confined", "strip"
    );
    private static final List<String> HIGH_HI = List.of(
            "\u092e\u093e\u0930\u093e", "\u0927\u092e\u0915\u0940",
            "\u091c\u092c\u0930\u0926\u0938\u094d\u0924\u0940",
            "\u0936\u0930\u093e\u092c", "\u092c\u0902\u0926", "\u0921\u0930\u093e\u092f\u093e"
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
        boolean physicalViolence = "Physical violence".equalsIgnoreCase(category);

        for (String kw : CRITICAL_EN) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.CRITICAL, "EN critical indicator");
        }
        for (String kw : CRITICAL_HI) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.CRITICAL, "HI critical indicator");
        }
        for (String kw : HIGH_EN) {
            if (lower.contains(kw)) {
                SeverityLevel level = physicalViolence ? SeverityLevel.CRITICAL : SeverityLevel.HIGH;
                return new TriageResult(level, "EN high indicator");
            }
        }
        for (String kw : HIGH_HI) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.HIGH, "HI high indicator");
        }
        for (String kw : MEDIUM_EN) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.MEDIUM, "EN medium indicator");
        }
        for (String kw : LOW_EN) {
            if (lower.contains(kw)) return new TriageResult(SeverityLevel.LOW, "EN low indicator");
        }

        return new TriageResult(SeverityLevel.LOW, "No high-risk indicators detected");
    }
}
