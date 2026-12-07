package com.dharun.aiqa.ai;

import com.dharun.aiqa.config.ConfigManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class GeminiProviderTest {

    private static final String SCHEMA = """
            {"type":"object",
             "properties":{"status":{"type":"string"}},
             "required":["status"],
             "additionalProperties":false}
            """;

    @Test(groups = {"ai"}, description = "Live check: provider reaches Gemini and returns schema-shaped JSON")
    public void providerReturnsStructuredJson() throws Exception {
        if (!ConfigManager.isAiEnabled()) {
            throw new SkipException("GEMINI_API_KEY is not set (or ai.enabled=false); live AI test skipped");
        }

        AIProvider.Response response = new GeminiProvider()
                .complete("You reply with JSON only.", "Return the status 'ok'.", "ping", SCHEMA);

        JsonNode json = new ObjectMapper().readTree(response.text());
        Assert.assertTrue(json.hasNonNull("status"), "Response should contain a 'status' field: " + response.text());
        Assert.assertTrue(response.inputTokens() > 0, "Token usage should be reported");
    }
}