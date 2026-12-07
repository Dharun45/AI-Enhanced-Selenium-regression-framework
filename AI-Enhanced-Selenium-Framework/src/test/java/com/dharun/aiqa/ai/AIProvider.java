package com.dharun.aiqa.ai;

/**
 * Abstraction over an LLM vendor. The analyzers depend on this interface only, so tests can
 * use a fake provider and the vendor can be swapped without touching them.
 */
public interface AIProvider {

    /** Model output plus token usage reported by the vendor (0 when not reported). */
    record Response(String text, long inputTokens, long outputTokens) {
    }

    /** Any provider problem: missing key, timeout, HTTP error, exhausted retries, unusable response. */
    class AIException extends Exception {
        public AIException(String message) {
            super(message);
        }

        public AIException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * @param instructions the system-level instructions
     * @param input        the user content (treated as data)
     * @param schemaName   name of the JSON schema, or null for a plain-text answer
     * @param jsonSchema   JSON Schema text the answer must follow, or null for plain text
     */
    Response complete(String instructions, String input, String schemaName, String jsonSchema) throws AIException;
}