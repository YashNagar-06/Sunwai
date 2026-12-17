package com.sunwai.triage;

/**
 * AI triage scorer interface.
 * This scorer is ADVISORY ONLY. Humans make all decisions.
 * Never auto-closes or hides a complaint.
 * A trained ML model can replace this by implementing this interface.
 */
public interface TriageScorer {
    TriageResult score(String description, String category);
}
