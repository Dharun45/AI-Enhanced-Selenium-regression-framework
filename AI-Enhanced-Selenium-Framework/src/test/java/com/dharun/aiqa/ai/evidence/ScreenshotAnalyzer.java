package com.dharun.aiqa.ai.evidence;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

/**
 * Captures a failure screenshot and prepares it for later AI use.
 * It does not interpret pixels itself; it only saves and encodes the image.
 */
public class ScreenshotAnalyzer {

    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    public Optional<Path> capture(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return Optional.empty();
        }
        try {
            byte[] bytes = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(SCREENSHOT_DIR);
            String fileName = sanitize(testName) + "_" + LocalDateTime.now().format(TIME_FORMAT) + ".png";
            Path file = SCREENSHOT_DIR.resolve(fileName);
            Files.write(file, bytes);
            return Optional.of(file);
        } catch (Exception e) {
            System.err.println("[Evidence] Screenshot capture failed: " + e.getMessage());
            return Optional.empty();
        }
    }

    /** Base64 text, ready to attach to a multimodal Gemini request later. */
    public Optional<String> toBase64(Path screenshot) {
        if (screenshot == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Base64.getEncoder().encodeToString(Files.readAllBytes(screenshot)));
        } catch (IOException e) {
            System.err.println("[Evidence] Screenshot encoding failed: " + e.getMessage());
            return Optional.empty();
        }
    }

    private String sanitize(String name) {
        return (name == null || name.isBlank()) ? "unknown_test" : name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}