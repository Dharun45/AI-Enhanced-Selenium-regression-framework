package com.dharun.aiqa.ai;

import com.dharun.aiqa.config.ConfigManager;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/**
 * Everything the AI is allowed to see about a failure. Built ONLY through {@link #of}, which sanitizes
 * every text field, so secrets and machine details never leave this machine.
 */
public record FailureContext(String testName, String exceptionType, String exceptionMessage,
                             String stackTraceExcerpt, String logExcerpt, String pageUrl, String browser) {

    private static final int MAX_MESSAGE_CHARS = 1500;
    private static final int MAX_STACK_LINES = 25;
    private static final int MAX_LOG_LINES = 40;
    private static final Path LOG_FILE = Path.of("logs", "execution.log");

    public static FailureContext of(String testName, Throwable error, String pageUrl, String browser) {
        return new FailureContext(
                testName,
                error == null ? "unknown" : error.getClass().getName(),
                truncate(sanitize(stripSeleniumEnvironmentInfo(error == null ? "" : String.valueOf(error.getMessage()))),
                        MAX_MESSAGE_CHARS),
                sanitize(stackExcerpt(error)),
                sanitize(logTail()),
                sanitize(pageUrl),
                browser);
    }

    /** Redacts credentials, tokens and user-specific paths. Bearer is first so "Authorization: Bearer x" is fully covered. */
    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        String result = text;
        String appPassword = ConfigManager.appPassword();
        if (!appPassword.isBlank()) {
            result = result.replace(appPassword, "[REDACTED]");
        }
        result = result.replaceAll("(?i)bearer\\s+\\S+", "Bearer [REDACTED]");
        result = result.replaceAll("\\b(?:sk-|AIza)[A-Za-z0-9_\\-]{10,}", "[REDACTED]");
        result = result.replaceAll(
                "(?i)\\b(password|passwd|pwd|secret|token|api[_-]?key|authorization)\\b\\s*[=:]\\s*\\S+", "$1=[REDACTED]");
        result = result.replaceAll("(?i)([A-Z]:\\\\Users\\\\)[^\\\\\\s]+", "$1[USER]");
        return result;
    }

    /** Selenium appends "Build info / System info" (host name, IP, OS) to messages; the AI does not need it. */
    private static String stripSeleniumEnvironmentInfo(String message) {
        List<String> markers = List.of("Build info:", "System info:", "Driver info:", "Session ID:");
        int cut = message.length();
        for (String marker : markers) {
            int index = message.indexOf(marker);
            if (index >= 0) {
                cut = Math.min(cut, index);
            }
        }
        return message.substring(0, cut).trim();
    }

    private static String stackExcerpt(Throwable error) {
        if (error == null) {
            return "";
        }
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        String[] lines = writer.toString().split("\\R");
        return String.join("\n", Arrays.copyOf(lines, Math.min(lines.length, MAX_STACK_LINES)));
    }

    private static String logTail() {
        try {
            List<String> lines = Files.readAllLines(LOG_FILE);
            return String.join("\n", lines.subList(Math.max(0, lines.size() - MAX_LOG_LINES), lines.size()));
        } catch (IOException | RuntimeException e) {
            return "";   // no log available is fine; the analysis just has less to go on
        }
    }

    private static String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max) + "...[truncated]";
    }
}