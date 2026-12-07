package com.dharun.aiqa.ai;

import java.util.List;

/**
 * Structured AI answer. It is a HYPOTHESIS: status is always HYPOTHESIS_UNVERIFIED, because the AI
 * only saw the supplied text and verified nothing.
 */
public record AIAnalysisResult(String category, String likelyRootCause, List<String> evidence,
                               String confidence, List<String> debuggingSteps,
                               String recommendedAction, String status) {

    public static final String STATUS_UNVERIFIED = "HYPOTHESIS_UNVERIFIED";

    /** The disclaimer is part of the output on purpose. */
    public String toDisplayText() {
        return "AI HYPOTHESIS (unverified; the test result is decided by assertions only)\n"
                + "Category: " + category + " | Confidence: " + confidence + "\n"
                + "Likely root cause: " + likelyRootCause + "\n"
                + "Evidence:\n  - " + String.join("\n  - ", evidence) + "\n"
                + "Debugging steps:\n  - " + String.join("\n  - ", debuggingSteps) + "\n"
                + "Recommended action: " + recommendedAction;
    }
}