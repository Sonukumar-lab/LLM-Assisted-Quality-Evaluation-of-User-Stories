package com.llms;
import okhttp3.*;
import com.google.gson.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class Llama implements LLMService {
    // Apni valid OpenRouter API key yahan daalein
    private static final String API_KEY = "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"; // <- CHANGE THIS
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";

    @Override
    public String getId()
    {
        return "Llama";
    }
    @Override
    public String callApi(String finalPrompt) throws IOException {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS) // zyada rakho
                .build();


        // Create messages array
        JsonArray messages = new JsonArray();

        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content",
                "You are a strict JSON generator. Return ONLY valid JSON. Do not add explanations or text outside JSON.");

        messages.add(systemMessage);

        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", finalPrompt);
        messages.add(userMessage);

        // Build request body
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", "meta-llama/llama-4-scout");  // You can also use gpt-4 here if needed
        requestBody.add("messages", messages);
        requestBody.addProperty("max_tokens", 1500);

        RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        // Build request
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("HTTP-Referer", "https://yourdomain.com")  // REQUIRED: Use your domain or GitHub page
                .addHeader("X-Title", "AgileUserStoryValidator")
                .post(body)
                .build();

        // Execute
        Response response = client.newCall(request).execute();

        if (!response.isSuccessful()) {
            System.out.println("API response: " + response.body().string());
            throw new IOException("Unexpected response code: " + response.code() + " - " + response.message());
        }

        // Parse response
        String responseBody = response.body().string();
        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

        JsonArray choices = jsonResponse.getAsJsonArray("choices");
        String reply = "";

        if (choices != null && choices.size() > 0) {
            JsonObject messageObj = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            if (messageObj.has("content")) {
                reply = messageObj.get("content").getAsString();
            }
        }

        return reply.trim();
    }
}
