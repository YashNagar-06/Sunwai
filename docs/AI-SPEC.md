# AI Triage Specification

## What it does

The triage scorer assigns a severity suggestion (CRITICAL / HIGH / MEDIUM / LOW) to each complaint using rule-based keyword matching across English and Hindi text.

The result is shown in the Committee dashboard as **"AI suggestion (advice only)"**.

## What it does NOT do

- It does NOT make final decisions.
- It does NOT auto-close, auto-dismiss, or hide any complaint.
- It does NOT reduce the urgency of a complaint.
- It does NOT notify anyone based solely on its score.

A human committee member reviews every complaint regardless of the AI suggestion.

## How it works

1. Description text is lowercased and checked against keyword lists in order: CRITICAL → HIGH → MEDIUM → LOW.
2. The first matching keyword determines the severity.
3. Category weights: "Physical violence" can elevate HIGH to CRITICAL.
4. If no keywords match: LOW with reason "No high-risk indicators detected".

## Accuracy limits

- **False positives**: A complaint may score CRITICAL due to a keyword used in a non-threatening context.
- **False negatives**: A serious complaint may score LOW if it uses language not in the keyword list.
- **Language coverage**: English and Hindi keywords are partial. Regional language variations are not covered.
- **No context understanding**: The scorer cannot understand sarcasm, euphemism, or complex narrative.

## Extension point

Replace `RuleBasedTriageScorer` with a trained model by implementing the `TriageScorer` interface:

```java
@Service
@Primary
public class MlTriageScorer implements TriageScorer {
    public TriageResult score(String description, String category) { ... }
}
```

## Dataset a trained model would need

- Minimum 500 labelled complaints per severity level (CRITICAL, HIGH, MEDIUM, LOW)
- Balanced across categories
- Reviewed and labelled by domain experts (committee members, legal advisors)
- Both English and Hindi examples
- De-identified (no real Scholar IDs or names)
- Consent from complainants for use in training
