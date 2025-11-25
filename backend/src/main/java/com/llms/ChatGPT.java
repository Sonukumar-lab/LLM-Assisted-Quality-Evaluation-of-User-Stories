package com.llms;
import okhttp3.*;
import com.google.gson.*;
import java.io.IOException;

public class ChatGPT implements LLMService {
    // Apni valid OpenRouter API key yahan daalein
    private static final String API_KEY = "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"; // <- API 3
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";

    @Override
    public String getId()
    {
        return "ChatGPT";
    }
    @Override
    public String callApi(String finalPrompt) throws IOException {
        OkHttpClient client = new OkHttpClient();


        // Create messages array
        JsonArray messages = new JsonArray();

        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", "You are a helpful assistant.");
        messages.add(systemMessage);

        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", finalPrompt);
        messages.add(userMessage);

        // Build request body
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", "openai/gpt-3.5-turbo");  // You can also use gpt-4 here if needed
        requestBody.add("messages", messages);
        requestBody.addProperty("max_tokens", 3500);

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
