package com.epam.setai.module3.llm;

import com.epam.setai.module3.config.AppConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class LlmClient {

    private final boolean mockMode;
    private final String apiBaseUrl;
    private final String deploymentName;
    private final String apiKey;
    private final String temperature;
    private final String topP;
    private final ObjectMapper mapper = new ObjectMapper();

    public LlmClient() {
        this.mockMode = AppConfig.getBoolean("MOCK_LLM", true);
        this.apiBaseUrl = AppConfig.get("API_BASE_URL", "https://ai-proxy.lab.epam.com");
        this.deploymentName = AppConfig.get("API_DEPLOYMENT_NAME", "");
        this.apiKey = AppConfig.get("API_KEY", "");
        this.temperature = AppConfig.get("LLM_TEMPERATURE", "");
        this.topP = AppConfig.get("LLM_TOP_P", "");
    }

    public String generate(String prompt) {
        if (mockMode) return mockResponse(prompt);

        if (apiKey.isBlank()) throw new IllegalStateException("API_KEY is missing. Put it into local .env.");
        if (deploymentName.isBlank()) throw new IllegalStateException("API_DEPLOYMENT_NAME is missing.");

        return callDial(prompt);
    }

    private String mockResponse(String prompt) {
        String lower = prompt == null ? "" : prompt.toLowerCase();
        if (lower.contains("repair")) {
            return "{\"repaired\":true,\"verified\":true,\"changedFile\":\"TodoPage.java\",\"explanation\":\"Mock repair analysis completed.\",\"actions\":[\"Inspect page object\",\"Fix locator\",\"Re-run tests\"]}";
        }
        return "{\"successful\":true,\"summary\":\"Mock execution analysis completed.\",\"suspectedRootCause\":\"Mock mode enabled.\",\"recommendedActions\":[\"Set MOCK_LLM=false for real DIAL mode\"]}";
    }

    private String callDial(String prompt) {
        try {
            String url = apiBaseUrl + "/openai/deployments/" + deploymentName + "/completions";
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Api-Key", apiKey);
            conn.setDoOutput(true);

            String payload = buildPayload(prompt);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            String body = read(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());

            if (code != 200) {
                throw new RuntimeException("DIAL API error: HTTP " + code + " | body=" + body);
            }

            JsonNode response = mapper.readTree(body);
            return response.at("/choices/0/message/content").asText("");
        } catch (Exception e) {
            throw new RuntimeException("Failed to call DIAL LLM", e);
        }
    }

    private String buildPayload(String prompt) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"model\":\"").append(escape(deploymentName)).append("\",");
        json.append("\"messages\":[{\"role\":\"user\",\"content\":\"").append(escape(prompt)).append("\"}]");
        if (!temperature.isBlank()) json.append(",\"temperature\":").append(temperature);
        if (!topP.isBlank()) json.append(",\"top_p\":").append(topP);
        json.append("}");
        return json.toString();
    }

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String read(InputStream stream) throws Exception {
        if (stream == null) return "";
        return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }
}
