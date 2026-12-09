package com.dharun.aiqa.ai.evidence;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import java.nio.file.Path;

/**
 * Collects page-level facts (DOM summary and screenshot) at the moment of failure.
 * Exception details are NOT collected here; FailureContext already owns those.
 * Never throws: evidence collection must not change a test result.
 */
public class FailureEvidenceCollector {

    private static final Logger LOG = LogManager.getLogger(FailureEvidenceCollector.class);

    private final ScreenshotAnalyzer screenshotAnalyzer = new ScreenshotAnalyzer();
    private final DOMAnalyzer domAnalyzer = new DOMAnalyzer();

    public record PageEvidence(DOMAnalyzer.DomSummary dom, Path screenshot) {
        public static PageEvidence empty() {
            return new PageEvidence(null, null);
        }
    }

    public PageEvidence collect(WebDriver driver, String testName) {
        if (driver == null) {
            return PageEvidence.empty();
        }
        Path screenshot = null;
        DOMAnalyzer.DomSummary dom = null;

        // Separate try blocks: a screenshot problem must not lose the DOM evidence, and vice versa.
        try {
            screenshot = screenshotAnalyzer.capture(driver, testName).orElse(null);
        } catch (RuntimeException e) {
            LOG.warn("Screenshot evidence unavailable for '{}': {}", testName, e.toString());
        }
        try {
            dom = domAnalyzer.analyze(driver);
        } catch (RuntimeException e) {
            LOG.warn("DOM evidence unavailable for '{}': {}", testName, e.toString());
        }
        return new PageEvidence(dom, screenshot);
    }
}