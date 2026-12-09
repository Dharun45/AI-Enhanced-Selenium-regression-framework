package com.dharun.aiqa.ai.evidence;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads facts from the live page: URL, title, visible error messages,
 * interactive elements, and a trimmed copy of the HTML.
 * Input values are never read, so passwords or typed data are not captured.
 */
public class DOMAnalyzer {

    private static final int MAX_ELEMENTS = 40;
    private static final int MAX_HTML_CHARS = 6000;
    private static final int MAX_TEXT_CHARS = 60;

    private static final String ERROR_SELECTOR =
            "[data-test='error'], .error-message-container, [role='alert']";
    private static final String INTERACTIVE_SELECTOR =
            "input, button, a, select, textarea, [data-test]";

    public record DomSummary(String url,
                             String title,
                             List<String> visibleErrors,
                             List<String> interactiveElements,
                             String trimmedHtml) {
    }

    public DomSummary analyze(WebDriver driver) {
        String url = safe(() -> driver.getCurrentUrl());
        String title = safe(() -> driver.getTitle());
        return new DomSummary(url, title, visibleErrors(driver), interactiveElements(driver), trimmedHtml(driver));
    }

    private List<String> visibleErrors(WebDriver driver) {
        List<String> errors = new ArrayList<>();
        try {
            for (WebElement element : driver.findElements(By.cssSelector(ERROR_SELECTOR))) {
                try {
                    if (element.isDisplayed() && !element.getText().isBlank()) {
                        errors.add(cut(element.getText().trim(), 200));
                    }
                } catch (Exception ignored) {
                    // element went stale; skip it
                }
            }
        } catch (Exception e) {
            System.err.println("[Evidence] Error-message scan failed: " + e.getMessage());
        }
        return errors;
    }

    private List<String> interactiveElements(WebDriver driver) {
        List<String> result = new ArrayList<>();
        try {
            for (WebElement element : driver.findElements(By.cssSelector(INTERACTIVE_SELECTOR))) {
                if (result.size() >= MAX_ELEMENTS) {
                    break;
                }
                try {
                    result.add(describe(element));
                } catch (Exception ignored) {
                    // stale element; skip it
                }
            }
        } catch (Exception e) {
            System.err.println("[Evidence] Element scan failed: " + e.getMessage());
        }
        return result;
    }

    private String describe(WebElement e) {
        return "<" + e.getTagName()
                + attr(e, "id") + attr(e, "name") + attr(e, "data-test") + attr(e, "type")
                + " displayed=" + e.isDisplayed()
                + " enabled=" + e.isEnabled()
                + " text='" + cut(e.getText().trim(), MAX_TEXT_CHARS) + "'>";
    }

    private String attr(WebElement e, String name) {
        String value = e.getDomAttribute(name);
        return (value == null || value.isBlank()) ? "" : " " + name + "=" + value;
    }

    private String trimmedHtml(WebDriver driver) {
        try {
            String html = driver.getPageSource();
            if (html == null) {
                return "";
            }
            html = html.replaceAll("(?is)<script.*?</script>", "")
                    .replaceAll("(?is)<style.*?</style>", "")
                    .replaceAll("\\s+", " ");
            return cut(html, MAX_HTML_CHARS);
        } catch (Exception e) {
            return "";
        }
    }

    private String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }

    private String safe(java.util.function.Supplier<String> supplier) {
        try {
            String value = supplier.get();
            return value == null ? "" : value;
        } catch (Exception e) {
            return "";
        }
    }
}