package com.dharun.aiqa.ai;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class FailureAnalyzerTest {

    private static final String GOOD_JSON = """
            {"category":"LOCATOR_INSTABILITY","likelyRootCause":"The id 'user-nme' does not exist",
             "evidence":["waiting for visibility of By.id: user-nme"],"confidence":"MEDIUM",
             "debuggingSteps":["Inspect the element in DevTools"],"recommendedAction":"Correct the locator"}
            """;

    private static FailureContext context(String message) {
        return FailureContext.of("SampleTest.sample", new RuntimeException(message),
                "https://www.saucedemo.com/", "CHROME");
    }

    @Test(groups = {"ai"})
    public void sanitizeRedactsCredentialsAndTokens() {
        String clean = FailureContext.sanitize(
                "password=secret_sauce token: abc123 Authorization: Bearer xyz.789 key AIzaSyABCDEFGHIJKLMNOPQRST");

        Assert.assertFalse(clean.contains("secret_sauce"), clean);
        Assert.assertFalse(clean.contains("abc123"), clean);
        Assert.assertFalse(clean.contains("xyz.789"), clean);
        Assert.assertFalse(clean.contains("AIzaSyABCDEFGHIJKLMNOPQRST"), clean);
    }

    @Test(groups = {"ai"})
    public void validResponseIsParsedAndMarkedUnverified() throws IOException {
        Path dir = Files.createTempDirectory("failure-analyzer-test");
        FailureAnalyzer analyzer = new FailureAnalyzer((i, in, n, s) -> new AIProvider.Response(GOOD_JSON, 10, 5), dir);

        Optional<AIAnalysisResult> result = analyzer.analyze(context("timeout"));

        Assert.assertTrue(result.isPresent());
        Assert.assertEquals(result.get().category(), "LOCATOR_INSTABILITY");
        Assert.assertEquals(result.get().status(), AIAnalysisResult.STATUS_UNVERIFIED);
        try (var files = Files.list(dir)) {
            Assert.assertEquals(files.count(), 1, "One analysis file should be saved");
        }
    }

    @Test(groups = {"ai"})
    public void unknownCategoryAndConfidenceFallBackToSafeValues() throws IOException {
        String json = "{\"category\":\"WEIRD\",\"likelyRootCause\":\"x\",\"evidence\":[],\"confidence\":\"CERTAIN\","
                + "\"debuggingSteps\":[],\"recommendedAction\":\"y\"}";
        FailureAnalyzer analyzer = new FailureAnalyzer((i, in, n, s) -> new AIProvider.Response(json, 0, 0),
                Files.createTempDirectory("failure-analyzer-test"));

        AIAnalysisResult result = analyzer.analyze(context("m")).orElseThrow();

        Assert.assertEquals(result.category(), "UNKNOWN");
        Assert.assertEquals(result.confidence(), "LOW");
    }

    @Test(groups = {"ai"})
    public void malformedResponseAndProviderOutageAreIsolated() throws IOException {
        Path dir = Files.createTempDirectory("failure-analyzer-test");

        Assert.assertTrue(new FailureAnalyzer((i, in, n, s) -> new AIProvider.Response("sorry, no", 0, 0), dir)
                .analyze(context("m")).isEmpty(), "Malformed output should yield no analysis");
        Assert.assertTrue(new FailureAnalyzer((i, in, n, s) -> {
            throw new AIProvider.AIException("simulated outage");
        }, dir).analyze(context("m")).isEmpty(), "An AI outage must not propagate");
    }

    @Test(groups = {"ai"})
    public void inputSentToProviderContainsNoSecrets() throws IOException {
        AtomicReference<String> captured = new AtomicReference<>("");
        FailureAnalyzer analyzer = new FailureAnalyzer((i, in, n, s) -> {
            captured.set(in);
            return new AIProvider.Response(GOOD_JSON, 0, 0);
        }, Files.createTempDirectory("failure-analyzer-test"));

        analyzer.analyze(context("login failed, password=secret_sauce"));

        Assert.assertFalse(captured.get().isEmpty(), "Provider should have been called");
        Assert.assertFalse(captured.get().contains("secret_sauce"), "A secret leaked into the AI input");
    }
}