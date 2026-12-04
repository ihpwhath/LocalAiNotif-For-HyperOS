package io.github.internetbugs.localainotif;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * OpenAI Chat Completions compatible online API backend using Android's built-in
 * {@link HttpURLConnection} and {@link org.json} without external dependencies.
 */
final class OnlineApiGenerator implements TextGenerator {
    static final int CONNECT_TIMEOUT_MS = 5_000;
    static final int READ_TIMEOUT_MS = 10_000;
    static final double DEFAULT_TEMPERATURE = 0.3d;
    private static final String NO_THINK_SUFFIX = "/no_think";

    private final String mApiUrl;
    private final String mApiKey;
    private final String mModel;
    private final double mTemperature;

    OnlineApiGenerator(String apiUrl, String apiKey, String model) {
        this(apiUrl, apiKey, model, DEFAULT_TEMPERATURE);
    }

    OnlineApiGenerator(String apiUrl, String apiKey, String model, double temperature) {
        mApiUrl = Config.sanitizeOnlineApiUrl(apiUrl);
        mApiKey = apiKey == null ? "" : apiKey.trim();
        mModel = Config.sanitizeOnlineApiModel(model);
        mTemperature = temperature;
    }

    @Override
    public String generate(String systemPrompt, String userPrompt, int maxTokens) {
        if (mApiKey.isEmpty()) {
            throw new IllegalStateException("Online API key is empty");
        }
        if (!mApiUrl.startsWith("http://") && !mApiUrl.startsWith("https://")) {
            throw new IllegalStateException("Invalid online API URL: " + mApiUrl);
        }

        HttpURLConnection conn = null;
        try {
            JSONObject payload = buildRequestPayload(systemPrompt, userPrompt, maxTokens);
            byte[] bodyBytes = payload.toString().getBytes(StandardCharsets.UTF_8);

            URL url = new URL(mApiUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoInput(true);
            conn.setDoOutput(true);
            conn.setUseCaches(false);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + mApiKey);
            conn.setFixedLengthStreamingMode(bodyBytes.length);

            try (OutputStream out = conn.getOutputStream()) {
                out.write(bodyBytes);
                out.flush();
            }

            int status = conn.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            String responseText = readStream(stream);

            if (status < 200 || status >= 300) {
                String detail = extractErrorMessage(responseText);
                if (detail.isEmpty()) {
                    detail = conn.getResponseMessage();
                }
                throw new IllegalStateException("HTTP " + status
                        + (detail == null || detail.isEmpty() ? "" : ": " + detail));
            }

            return parseResponseContent(responseText);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            String msg = e.getMessage();
            throw new IllegalStateException(
                    "Online API request failed: " + e.getClass().getSimpleName()
                            + (msg == null || msg.isEmpty() ? "" : " (" + msg + ")"),
                    e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private JSONObject buildRequestPayload(String systemPrompt, String userPrompt, int maxTokens)
            throws Exception {
        JSONObject payload = new JSONObject();
        payload.put("model", mModel);

        JSONArray messages = new JSONArray();
        if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
            messages.put(new JSONObject()
                    .put("role", "system")
                    .put("content", systemPrompt.trim()));
        }
        messages.put(new JSONObject()
                .put("role", "user")
                .put("content", stripNoThink(userPrompt)));
        payload.put("messages", messages);

        if (maxTokens > 0) {
            payload.put("max_tokens", maxTokens);
        }
        payload.put("temperature", mTemperature);
        return payload;
    }

    private static String stripNoThink(String prompt) {
        if (prompt == null) return "";
        String trimmed = prompt.trim();
        if (trimmed.endsWith(NO_THINK_SUFFIX)) {
            return trimmed.substring(0, trimmed.length() - NO_THINK_SUFFIX.length()).trim();
        }
        return trimmed;
    }

    private static String parseResponseContent(String responseText) throws Exception {
        if (responseText == null || responseText.trim().isEmpty()) {
            throw new IllegalStateException("Empty response from online API");
        }
        JSONObject root = new JSONObject(responseText);
        JSONArray choices = root.optJSONArray("choices");
        if (choices == null || choices.length() == 0) {
            throw new IllegalStateException("Missing choices in online API response");
        }
        JSONObject first = choices.optJSONObject(0);
        if (first == null) {
            throw new IllegalStateException("Invalid choice[0] in online API response");
        }
        JSONObject message = first.optJSONObject("message");
        if (message == null) {
            throw new IllegalStateException("Missing message in online API choice[0]");
        }
        String content = message.optString("content", "");
        return content == null ? "" : content.trim();
    }

    private static String extractErrorMessage(String errorBody) {
        if (errorBody == null || errorBody.trim().isEmpty()) return "";
        try {
            JSONObject root = new JSONObject(errorBody);
            JSONObject err = root.optJSONObject("error");
            if (err != null) {
                String msg = err.optString("message", "").trim();
                if (!msg.isEmpty()) return msg;
            }
            String msg = root.optString("message", "").trim();
            if (!msg.isEmpty()) return msg;
        } catch (Throwable ignored) {
        }
        String trimmed = errorBody.trim();
        return trimmed.length() > 240 ? trimmed.substring(0, 240) + "..." : trimmed;
    }

    private static String readStream(InputStream stream) throws IOException {
        if (stream == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
