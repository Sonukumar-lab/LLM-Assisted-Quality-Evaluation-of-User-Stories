package com.llms;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class LLMController {

    private final Gemini geminiService = new Gemini();
    private final ChatGPT gptService = new ChatGPT();
    private final Perplexity perplexityService = new Perplexity();
    private final Llama llamaService = new Llama();
    private final Gson gson = new Gson();

    private static final Map<String, List<Map<String, Object>>> evaluationStore = new HashMap<>();

    @PostMapping("/llm")
    public List<Map<String, Object>> callLLM(@RequestBody Map<String, String> request) {

        String input = request.getOrDefault("input", "").trim();
        String provider = request.getOrDefault("provider", "gemini");
        String mode = request.getOrDefault("mode", "Individual");

        List<Map<String, Object>> responseList = new ArrayList<>();

        try {
            // ---------------------- INPUT VALIDATION ----------------------
            if (input.isEmpty()) {
                return error("Input is empty");
            }

            // ---------------------- STORY SPLIT ----------------------
            String[] lines = input.split("\\r?\\n");
            List<String> stories = new ArrayList<>();
            for (String line : lines) {
                if (!line.trim().isEmpty()) stories.add(line.trim());
            }

            if (stories.isEmpty()) {
                return error("No valid user stories found");
            }

            boolean multipleStories = stories.size() > 1;

            // ---------------------- SELECT PROVIDER ----------------------
            LLMService service;
            switch (provider.toLowerCase()) {
                case "openai": service = gptService; break;
                case "perplexity": service = perplexityService; break;
                case "llama": service = llamaService; break;
                default: service = geminiService;
            }

            // ===================================================================
            // ---------------------------- MULTIPLE MODE -------------------------
            // ===================================================================
            if (mode.equalsIgnoreCase("Multiple") && multipleStories) {

                String combinedStories = String.join("\n", stories);
                String prompt = PromptManager.MULTIPLE_USER_STORIES_PROMPT +
                        "\n\nUser Stories:\n" + combinedStories;

                String result = service.callApi(prompt);
                String clean = sanitize(result);

                JsonElement parsed = safeParse(clean);
                if (parsed == null) return error("Invalid JSON returned from " + provider);

                List<Map<String, Object>> results = new ArrayList<>();
                List<String> combinedReasons = new ArrayList<>();
                List<String> combinedFixes = new ArrayList<>();
                boolean hasNo = false;

                if (parsed.isJsonArray()) {
                    for (JsonElement e : parsed.getAsJsonArray()) {
                        Map<String, Object> row = gson.fromJson(e, Map.class);
                        results.add(row);

                        String criteria = String.valueOf(row.get("criteria"));
                        String yesNo = String.valueOf(row.get("yesNo"));
                        String reason = String.valueOf(row.get("reason"));

                        if ("Yes".equalsIgnoreCase(yesNo)) {
                            combinedReasons.add(criteria + ": Yes - " + reason);

                        } else if ("No".equalsIgnoreCase(yesNo)) {
                            hasNo = true;
                            combinedReasons.add(criteria + ": No - " + reason);

                            Object fix = row.get("fix");
                            if (fix instanceof List<?> list && !list.isEmpty()) {
                                combinedFixes.add(String.valueOf(list.get(0)));
                            } else if (fix != null) {
                                combinedFixes.add(String.valueOf(fix));
                            }
                        }
                    }
                }

                Map<String, Object> combinedBlock = new HashMap<>();
                combinedBlock.put("story", "Combined User Stories");
                combinedBlock.put("results", results);
                combinedBlock.put("combinedReason", combinedReasons);
                combinedBlock.put("combinedFix", hasNo && !combinedFixes.isEmpty()
                        ? List.of(combinedFixes.get(0))
                        : null);

                responseList.add(combinedBlock);

                evaluationStore.computeIfAbsent(provider.toLowerCase(), k -> new ArrayList<>())
                        .addAll(responseList);

                return responseList;
            }

            // ===================================================================
            // ---------------------------- INDIVIDUAL MODE -----------------------
            // ===================================================================
            for (String story : stories) {

                String prompt = PromptManager.SINGLE_USER_STORY_PROMPT +
                        "\n\nUser Story: " + story;

                String result = service.callApi(prompt);
                String clean = sanitize(result);

                JsonElement parsed = safeParse(clean);
                if (parsed == null) return error("Invalid JSON returned from " + provider);

                List<Object> results = new ArrayList<>();

                if (parsed.isJsonArray()) {
                    for (JsonElement e : parsed.getAsJsonArray()) {
                        Map<String, Object> row = gson.fromJson(e, Map.class);

                        // ensure "correct" is always a list
                        if ("No".equalsIgnoreCase((String) row.get("yesNo"))) {
                            Object corrected = row.get("correct");
                            if (corrected == null)
                                row.put("correct", new ArrayList<>());
                            else if (!(corrected instanceof List))
                                row.put("correct", List.of(corrected.toString()));
                        }

                        results.add(row);
                    }
                }

                Map<String, Object> storyBlock = new HashMap<>();
                storyBlock.put("story", story);
                storyBlock.put("results", results);

                responseList.add(storyBlock);
            }

            evaluationStore.computeIfAbsent(provider.toLowerCase(), k -> new ArrayList<>())
                    .addAll(responseList);

        } catch (Exception e) {
            return error("Backend error: " + e.getMessage());
        }

        return responseList;
    }

    // =============== SAFE JSON PARSE ===============
    private JsonElement safeParse(String json) {
        try {
            if (json == null || json.isEmpty()) return null;
            if (!json.startsWith("[") && !json.startsWith("{")) return null;
            return JsonParser.parseString(json);
        } catch (Exception e) {
            return null;
        }
    }

    // =============== Sanitize LLM Output ===============
    private String sanitize(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();
    }

    // =============== Error Response (Always Valid JSON) ===============
    private List<Map<String, Object>> error(String message) {
        Map<String, Object> errorBlock = new HashMap<>();
        errorBlock.put("story", "Error");
        errorBlock.put("error", true);
        errorBlock.put("message", message);
        errorBlock.put("results", List.of());
        return List.of(errorBlock);
    }

    // =============== Evaluation API ===============
    @GetMapping("/evaluation/{provider}")
    public Map<String, Object> getEvaluationForModel(@PathVariable String provider) {
        List<Map<String, Object>> responses =
                evaluationStore.getOrDefault(provider.toLowerCase(), new ArrayList<>());

        return new EvaluationController()
                .evaluateModel(Map.of("provider", provider, "responses", responses));
    }
}
