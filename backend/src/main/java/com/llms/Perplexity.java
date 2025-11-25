package com.llms;
import java.util.concurrent.TimeUnit;

import okhttp3.*; // okhttp3 → HTTP request bhejne ke liye
import com.google.gson.*; // gson → JSON banane/parsing ke liye
import java.io.IOException;// IOException → Error handle karne ke liye jab request fail ho

// Ye class LLMService interface ko implement karti hai.
// Iska kaam: Perplexity AI API se baat karna aur User Story validate karna.
public class Perplexity implements LLMService {

    // ===== API CONFIGURATION =====
    private static final String API_KEY = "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"; // API1 key
    private static final String API_URL = "https://api.perplexity.ai/chat/completions";


    // ===== SERVICE ID =====
    // Service ka naam return karta hai (Interface ka requirement)
    @Override
    public String getId() {

        return "Perplexity";
    }

    // ===== MAIN METHOD: API CALL =====
    @Override
    public String callApi(String finalPrompt) throws IOException{


        // Step 1: HTTP Client banate hain
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS) // zyada rakho
                .build();


        // Step 4: Messages array banate hain (AI ko bhejne ke liye)-> flow ko represent karne ke liye ham message array bnate ha
        JsonArray messages = new JsonArray();

        // Step 5: System message add karte hain (AI ka role define karta hai)
        JsonObject systemMessage = new JsonObject();
        systemMessage.addProperty("role", "system");
        systemMessage.addProperty("content", "You are a helpful assistant who always replies in simple English.");
        messages.add(systemMessage);

        // Step 6: User message add karte hain (hamara prompt)
        JsonObject userMessage = new JsonObject();
        userMessage.addProperty("role", "user");
        userMessage.addProperty("content", finalPrompt);
        messages.add(userMessage);

        // Step 7: Request ka JSON body banate hain -> hum request ke liye ek JSON format mein body tayar karte hain.
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", "sonar-pro");
        requestBody.add("messages", messages);

        // Step 8: JSON ko HTTP request body me convert karte hain ->
        RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        // Step 9: HTTP request ka full object banate hain -> ek aisi request banate hain jo server ko data bheje, jisme sab kuch clear ho ki request kaise ki jaa rahi hai
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("HTTP-Referer", "https://yourdomain.com")
                .addHeader("X-Title", "AgileUserStoryValidator")
                .post(body)
                .build();

        // Step 10: Request execute karte hain aur response lete hain
        Response response = client.newCall(request).execute();
        // Step 11: Agar response successful nahi hai to error throw
        if (!response.isSuccessful()) {
            throw new IOException("Unexpected code: " + response);
        }

        // Step 12: Response ka body string me convert karte hain
        String responseBody = response.body().string();
        // Step 13: JSON parse karte hain
        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

        // Step 14: Choices array me AI ka reply hota hai
        JsonArray choices = jsonResponse.getAsJsonArray("choices");
        String reply = "";

        // Step 15: Agar content present hai to usko nikalte hain
        if (choices != null && choices.size() > 0) {
            JsonObject messageObj = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            if (messageObj.has("content")) {
                reply = messageObj.get("content").getAsString();
            }
        }
        // Step 16: Final reply return karte hain (extra spaces hata ke)
        return reply.trim();
    }
}
