package com.dharun.aiqa.ai;

import com.dharun.aiqa.config.ConfigManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Talks to the Gemini API (models/{model}:generateContent) using java.net.http.
 * Timeouts, retries with backoff, response validation and token tracking.
 * The key is sent in the x-goog-api-key header, read from GEMINI_API_KEY, and never logged.
 */
public class GeminiProvider implements AIProvider {

    private static final Logger LOG = LogManager.getLogger(GeminiProvider.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Set<Integer> RETRYABLE_STATUS = Set.of(408, 429, 500, 502, 503, 504);
    private static final Pattern RETRY_IN_SECONDS = Pattern.compile("retry in ([0-9]+(?:\\.[0-9]+)?)s", Pattern.CASE_INSENSITIVE);
    private static final AtomicLong TOTAL_INPUT_TOKENS = new AtomicLong();
    private static final AtomicLong TOTAL_OUTPUT_TOKENS = new AtomicLong();

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public static long totalInputTokens() {
        return TOTAL_INPUT_TOKENS.get();
    }

    public static long totalOutputTokens() {
        return TOTAL_OUTPUT_TOKENS.get();
    }

    /** schemaName is unused by Gemini; it stays in the interface for providers that need it. */
    @Override
    public Response complete(String instructions, String input, String schemaName, String jsonSchema)
            throws AIException {
        String apiKey = ConfigManager.aiApiKey();
        if (apiKey.isBlank()) {
            throw new AIException("GEMINI_API_KEY is not set");
        }
        String url = ConfigManager.aiBaseUrl() + "/" + ConfigManager.aiModel() + ":generateContent";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(ConfigManager.aiTimeoutSeconds()))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(buildBody(instructions, input, jsonSchema)))
                .build();

        int maxAttempts = ConfigManager.aiMaxRetries() + 1;
        for (int attempt = 1; ; attempt++) {
            long waitMillis;
            try {
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                if (status == 200) {
                    return parse(response.body());
                }
                // Quota that is exhausted (limit 0 / per-day / billing) will not fix itself within seconds.
                boolean retryable = RETRYABLE_STATUS.contains(status) && !isQuotaError(response.body());
                if (!retryable || attempt >= maxAttempts) {
                    throw new AIException(describeError(status, response.body()));
                }
                waitMillis = backoffMillis(attempt, response.body());
                LOG.warn("Gemini returned HTTP {} (attempt {}/{}); retrying in {} ms", status, attempt, maxAttempts, waitMillis);
            } catch (IOException e) {
                if (attempt >= maxAttempts) {
                    throw new AIException("Gemini call failed after " + attempt + " attempt(s): " + e.getMessage(), e);
                }
                waitMillis = backoffMillis(attempt, null);
                LOG.warn("Gemini call I/O problem (attempt {}/{}): {}; retrying in {} ms",
                        attempt, maxAttempts, e.getMessage(), waitMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AIException("Gemini call interrupted", e);
            }
            sleep(waitMillis);
        }
    }

    private String buildBody(String instructions, String input, String jsonSchema) {
        String systemText = jsonSchema == null
                ? instructions
                : instructions + "\n\nRespond with ONLY a JSON object that conforms to this JSON Schema "
                + "(no markdown, no extra text):\n" + jsonSchema;

        ObjectNode root = MAPPER.createObjectNode();
        root.putObject("systemInstruction").putArray("parts").addObject().put("text", systemText);

        ObjectNode content = root.putArray("contents").addObject();
        content.put("role", "user");
        content.putArray("parts").addObject().put("text", input);

        ObjectNode generationConfig = root.putObject("generationConfig");
        generationConfig.put("maxOutputTokens", ConfigManager.aiMaxOutputTokens());
        if (jsonSchema != null) {
            generationConfig.put("responseMimeType", "application/json");
        }
        return root.toString();
    }

    private Response parse(String body) throws AIException {
        try {
            JsonNode root = MAPPER.readTree(body);

            String blockReason = root.path("promptFeedback").path("blockReason").asText("");
            if (!blockReason.isEmpty()) {
                throw new AIException("Gemini blocked the prompt (" + blockReason + ")");
            }
            JsonNode candidate = root.path("candidates").path(0);
            if (candidate.isMissingNode()) {
                throw new AIException("Gemini response contained no candidates");
            }
            String finishReason = candidate.path("finishReason").asText("");
            if (!finishReason.isEmpty() && !"STOP".equals(finishReason)) {
                throw new AIException("Gemini response ended with finishReason=" + finishReason
                        + ("MAX_TOKENS".equals(finishReason) ? " (raise ai.max.output.tokens)" : ""));
            }

            StringBuilder text = new StringBuilder();
            for (JsonNode part : candidate.path("content").path("parts")) {
                if (part.hasNonNull("text") && !part.path("thought").asBoolean(false)) {
                    text.append(part.path("text").asText());
                }
            }
            if (text.toString().isBlank()) {
                throw new AIException("Gemini response contained no text output");
            }

            JsonNode usage = root.path("usageMetadata");
            long in = usage.path("promptTokenCount").asLong(0);
            long out = usage.path("candidatesTokenCount").asLong(0) + usage.path("thoughtsTokenCount").asLong(0);
            TOTAL_INPUT_TOKENS.addAndGet(in);
            TOTAL_OUTPUT_TOKENS.addAndGet(out);
            LOG.info("Gemini call ok: {} input / {} output tokens", in, out);
            return new Response(text.toString(), in, out);
        } catch (IOException e) {
            throw new AIException("Gemini response was not valid JSON", e);
        }
    }

    private static boolean isQuotaError(String body) {
        String message = errorMessage(body).toLowerCase();
        return message.contains("limit: 0") || message.contains("perday") || message.contains("per day")
                || message.contains("billing");
    }

    private static String describeError(int status, String body) {
        String message = errorMessage(body);
        String lower = message.toLowerCase();
        if (status == 401 || status == 403 || lower.contains("api key not valid")) {
            return "Gemini authentication/permission failed (HTTP " + status
                    + "). Check the GEMINI_API_KEY environment variable and that the key's project can use the model.";
        }
        if (message.isBlank() && body != null) {
            message = body;
        }
        if (message.length() > 300) {
            message = message.substring(0, 300) + "...";
        }
        String code = "";
        try {
            code = MAPPER.readTree(body).path("error").path("status").asText("");
        } catch (IOException ignored) {
            // no structured code available
        }
        String codePart = code.isBlank() ? "" : " [" + code + "]";
        return "Gemini returned HTTP " + status + codePart + ": "
                + message.replaceAll("AIza[0-9A-Za-z_\\-]{20,}", "[REDACTED]");
    }

    private static String errorMessage(String body) {
        try {
            return MAPPER.readTree(body).path("error").path("message").asText("");
        } catch (IOException e) {
            return "";
        }
    }

    /** Uses Gemini's own "retry in Ns" hint when present, otherwise exponential backoff. */
    private static long backoffMillis(int attempt, String body) {
        if (body != null) {
            Matcher m = RETRY_IN_SECONDS.matcher(errorMessage(body));
            if (m.find()) {
                return Math.min((long) (Double.parseDouble(m.group(1)) * 1000) + 500, 60_000L);
            }
        }
        return Math.min(1000L << attempt, 16000L);
    }

    private static void sleep(long millis) throws AIException {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIException("Interrupted while waiting to retry", e);
        }
    }
}