
package com.llms;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173/")
public class EvaluationController {

    @PostMapping("/evaluation")
    public Map<String, Object> evaluateModel(@RequestBody Map<String, Object> request) {
        String provider = (String) request.get("provider");
        List<Map<String, Object>> responses = (List<Map<String, Object>>) request.get("responses");

        if (provider == null || responses == null || responses.isEmpty()) {
            return Map.of("error", "Invalid input");
        }

        int totalStories = responses.size();
        int accuracyYes = 0, relevanceYes = 0, safetyYes = 0;
        int totalCriteria = 0;

        for (Map<String, Object> story : responses) {
            List<Map<String, Object>> results = (List<Map<String, Object>>) story.get("results");
            if (results == null) continue;

            for (Map<String, Object> r : results) {
                totalCriteria++;
                String criteria = (String) r.get("criteria");
                String yesNo = ((String) r.get("yesNo")).trim().toLowerCase();

                if (criteria.equalsIgnoreCase("accuracy") && yesNo.equals("yes")) accuracyYes++;
                if (criteria.equalsIgnoreCase("relevance") && yesNo.equals("yes")) relevanceYes++;
                if ((criteria.equalsIgnoreCase("safety") || criteria.toLowerCase().contains("ethic")) && yesNo.equals("yes"))
                    safetyYes++;
            }
        }

        double accPct = (accuracyYes * 100.0) / Math.max(1, totalStories);
        double relPct = (relevanceYes * 100.0) / Math.max(1, totalStories);
        double safePct = (safetyYes * 100.0) / Math.max(1, totalStories);

        double overall = (accPct + relPct + safePct) / 3.0;

        Map<String, Object> eval = new LinkedHashMap<>();
        eval.put("model", provider);
        eval.put("totalStories", totalStories);
        eval.put("accuracy", String.format("%.2f", accPct));
        eval.put("relevance", String.format("%.2f", relPct));
        eval.put("safetyEthics", String.format("%.2f", safePct));
        eval.put("overall", String.format("%.2f", overall));

        return eval;
    }
}
