package com.attendance.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

/**
 * Optional Google Gemini integration for natural-language attendance insights
 * and parent report remarks, with deterministic local fallback when GEMINI_API_KEY is unset.
 */
@Service
public class GeminiAiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiService.class);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    @Value("${app.ai.gemini-api-key:}")
    private String geminiApiKey = "";

    @Value("${app.ai.gemini-model:gemini-2.5-flash}")
    private String geminiModel = "gemini-2.5-flash";

    @Value("${app.ai.parent-remark-enabled:true}")
    private boolean parentRemarkEnabled = true;

    public GeminiAiService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(6))
                .build();
    }

    public boolean isGeminiConfigured() {
        return geminiApiKey != null && !geminiApiKey.isBlank();
    }

    public String generateParentReportRemark(Map<String, Object> anonymizedStats) {
        if (!parentRemarkEnabled || anonymizedStats == null) {
            return null;
        }

        String localFallback = buildLocalParentRemark(anonymizedStats);
        if (!isGeminiConfigured()) {
            return localFallback;
        }

        try {
            String contextJson = objectMapper.writeValueAsString(anonymizedStats);
            String prompt = "You are writing a short, constructive 2-sentence academic remark for a parent's monthly college attendance email. "
                    + "Base your response ONLY on these anonymized metrics (do not invent numbers): " + contextJson;

            String geminiText = callGemini(prompt);
            return (geminiText != null && !geminiText.isBlank()) ? geminiText.trim() : localFallback;
        } catch (Exception e) {
            log.warn("Gemini parent remark fallback triggered: {}", e.getMessage());
            return localFallback;
        }
    }

    public Map<String, Object> answerAttendanceQuestion(
            String question,
            String roleScope,
            Map<String, Object> metricsContext) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Please enter a question for the AI assistant.");
        }

        String trimmedQuestion = question.trim();
        Map<String, Object> result = new LinkedHashMap<>();

        if (isGeminiConfigured()) {
            try {
                String contextJson = objectMapper.writeValueAsString(metricsContext);
                String prompt = "You are an Academic Attendance Analytics Assistant for role=" + roleScope + ". "
                        + "Answer concisely and accurately using ONLY this verified JSON snapshot:\n"
                        + contextJson + "\n\nUser Question: " + trimmedQuestion;

                String geminiReply = callGemini(prompt);
                if (geminiReply != null && !geminiReply.isBlank()) {
                    result.put("answer", geminiReply.trim());
                    result.put("provider", "GEMINI");
                    result.put("model", geminiModel);
                    result.put("geminiConfigured", true);
                    return result;
                }
            } catch (Exception e) {
                log.warn("Gemini assistant call fell back to local analytics: {}", e.getMessage());
            }
        }

        result.put("answer", buildLocalAssistantAnswer(trimmedQuestion, roleScope, metricsContext));
        result.put("provider", "LOCAL_ANALYTICS");
        result.put("model", "deterministic-analytics-v1");
        result.put("geminiConfigured", isGeminiConfigured());
        return result;
    }

    private String callGemini(String prompt) throws Exception {
        String safeModel = (geminiModel == null || geminiModel.isBlank()) ? "gemini-2.5-flash" : geminiModel.trim();
        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + safeModel + ":generateContent";

        Map<String, Object> payload = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt))
                )),
                "generationConfig", Map.of(
                        "temperature", 0.2,
                        "maxOutputTokens", 350
                )
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(12))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", geminiApiKey.trim())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("Gemini HTTP " + response.statusCode());
        }

        JsonNode root = objectMapper.readTree(response.body());
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        return textNode.isMissingNode() ? null : textNode.asText();
    }

    @SuppressWarnings("unchecked")
    private String buildLocalParentRemark(Map<String, Object> stats) {
        double pct = stats.get("overallPercentage") instanceof Number n ? n.doubleValue() : 0.0;
        long total = stats.get("overallTotal") instanceof Number n ? n.longValue() : 0L;
        long present = stats.get("overallPresent") instanceof Number n ? n.longValue() : 0L;
        boolean promoted = Boolean.TRUE.equals(stats.get("promotedDuringMonth"));

        List<String> lowSubjects = stats.get("lowSubjects") instanceof List<?> list
                ? list.stream().map(String::valueOf).toList()
                : List.of();

        StringBuilder sb = new StringBuilder();
        if (pct >= 85.0) {
            sb.append(String.format(Locale.ROOT,
                    "Excellent consistency with %.1f%% overall attendance (%d of %d sessions).",
                    pct, present, total));
        } else if (pct >= 75.0) {
            sb.append(String.format(Locale.ROOT,
                    "Satisfactory standing at %.1f%% (%d of %d sessions), meeting the 75%% attendance benchmark.",
                    pct, present, total));
        } else {
            sb.append(String.format(Locale.ROOT,
                    "Attendance stands at %.1f%% (%d of %d sessions), which is below the 75%% academic requirement.",
                    pct, present, total));
        }

        if (!lowSubjects.isEmpty()) {
            sb.append(" Focus needed in: ").append(String.join(", ", lowSubjects)).append(".");
        } else if (promoted) {
            sb.append(" Records reflect continuity across the class promotion during this period.");
        } else {
            sb.append(" Keep up regular participation across all subjects.");
        }
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private String buildLocalAssistantAnswer(String question, String roleScope, Map<String, Object> ctx) {
        String q = question.toLowerCase(Locale.ROOT);
        List<Map<String, Object>> atRisk = ctx.get("atRiskStudents") instanceof List<?> l
                ? (List<Map<String, Object>>) l : List.of();
        List<Map<String, Object>> anomalies = ctx.get("anomalies") instanceof List<?> l
                ? (List<Map<String, Object>>) l : List.of();
        Map<String, Object> stats = ctx.get("stats") instanceof Map<?, ?> m
                ? (Map<String, Object>) m : Map.of();

        if (q.contains("anomal") || q.contains("spoof") || q.contains("proxy") || q.contains("gps") || q.contains("fraud")) {
            if (anomalies.isEmpty()) {
                return "Security Audit (" + roleScope + "): No biometric borderline or duplicate-GPS anomalies are currently flagged.";
            }
            StringBuilder sb = new StringBuilder("Detected " + anomalies.size() + " flagged check-in anomaly record(s):\n");
            anomalies.stream().limit(5).forEach(a -> sb.append(String.format("- %s (%s) in %s: %s\n",
                    a.getOrDefault("studentName", "Student"),
                    a.getOrDefault("zprn", "N/A"),
                    a.getOrDefault("subjectName", "Subject"),
                    a.getOrDefault("anomalyReason", "Flagged"))));
            return sb.toString().trim();
        }

        if (q.contains("risk") || q.contains("below") || q.contains("75") || q.contains("defaulter") || q.contains("low")) {
            if (atRisk.isEmpty()) {
                return "Risk Summary (" + roleScope + "): All tracked students with active sessions are currently meeting or above the 75% benchmark.";
            }
            StringBuilder sb = new StringBuilder("Found " + atRisk.size() + " at-risk / critical subject enrollment(s) below 75%:\n");
            atRisk.stream().limit(6).forEach(r -> sb.append(String.format("- %s (%s) — %s: %s%% [%s]\n",
                    r.getOrDefault("studentName", "Student"),
                    r.getOrDefault("zprn", "N/A"),
                    r.getOrDefault("subjectCode", r.getOrDefault("subjectName", "Subject")),
                    r.getOrDefault("percentage", 0),
                    r.getOrDefault("riskLevel", "AT_RISK"))));
            return sb.toString().trim();
        }

        StringBuilder summary = new StringBuilder("Attendance Snapshot (" + roleScope + "): ");
        if (!stats.isEmpty()) {
            summary.append(stats.entrySet().stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .reduce((a, b) -> a + ", " + b).orElse(""));
        }
        summary.append(String.format(" | At-risk alerts: %d | Flagged security anomalies: %d.",
                atRisk.size(), anomalies.size()));
        if (!isGeminiConfigured()) {
            summary.append(" (Built-in analytics mode; set GEMINI_API_KEY in .env for generative Q&A.)");
        }
        return summary.toString();
    }
}
