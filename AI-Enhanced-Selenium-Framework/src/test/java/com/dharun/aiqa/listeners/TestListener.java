package com.dharun.aiqa.listeners;

import com.dharun.aiqa.ai.AIAnalysisResult;
import com.dharun.aiqa.ai.FailureAnalyzer;
import com.dharun.aiqa.ai.FailureContext;
import com.dharun.aiqa.base.BaseTest;
import com.dharun.aiqa.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.SkipException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Observes results only. It never changes a test outcome and never lets an exception escape:
 * failures here (or in the AI call) are logged and ignored. AI analysis runs on a background thread.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    private record PendingAnalysis(String testName, Future<Optional<AIAnalysisResult>> future) {
    }

    private final List<PendingAnalysis> pending = new ArrayList<>();
    private final ExecutorService aiExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "ai-analysis");
        thread.setDaemon(true);   // never keeps the JVM alive
        return thread;
    });
    private FailureAnalyzer analyzer;
    private int submitted;

    @Override
    public void onStart(ITestContext context) {
        LOG.info("AI failure analysis: {}", ConfigManager.isAiEnabled()
                ? "enabled (max " + ConfigManager.aiMaxAnalyses() + " per run)"
                : "disabled (no GEMINI_API_KEY or ai.enabled=false); tests run normally");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        try {
            String testName = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName();
            Throwable error = result.getThrowable();
            LOG.error("FAILED: {} | {}", testName, error == null ? "no exception" : error.toString());

            if (!ConfigManager.isAiEnabled() || error == null || error instanceof SkipException
                    || submitted >= ConfigManager.aiMaxAnalyses()) {
                return;
            }
            WebDriver driver = result.getInstance() instanceof BaseTest baseTest ? baseTest.getDriver() : null;
            if (driver == null) {
                return;   // only browser tests are analysed
            }
            // Evidence is collected NOW, while the browser is still open; the slow AI call runs in the background.
            FailureContext context = FailureContext.of(testName, error, currentUrl(driver), ConfigManager.browser().name());
            if (analyzer == null) {
                analyzer = new FailureAnalyzer();
            }
            submitted++;
            pending.add(new PendingAnalysis(testName, aiExecutor.submit(() -> analyzer.analyze(context))));
        } catch (RuntimeException e) {
            LOG.warn("TestListener could not process a failure (test result is unaffected): {}", e.toString());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        for (PendingAnalysis item : pending) {
            try {
                Optional<AIAnalysisResult> analysis =
                        item.future().get(ConfigManager.aiTimeoutSeconds() * 2L, TimeUnit.SECONDS);
                analysis.ifPresent(a -> LOG.info("AI analysis for {}:\n{}", item.testName(), a.toDisplayText()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                item.future().cancel(true);
                break;
            } catch (Exception e) {
                LOG.warn("AI analysis for {} did not complete: {}", item.testName(), e.toString());
                item.future().cancel(true);
            }
        }
        pending.clear();
    }

    private static String currentUrl(WebDriver driver) {
        try {
            return driver.getCurrentUrl();
        } catch (RuntimeException e) {
            return "unavailable";
        }
    }
}