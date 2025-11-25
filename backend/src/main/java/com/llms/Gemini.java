package com.llms;
import okhttp3.*;
import com.google.gson.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class Gemini implements LLMService {

    // Apna Gemini API key yahan dalein
    private static final String API_KEY = "AIzaSyDHuPGBCBjjCWnBTH7ShHN1PxtDbd0x4NI"; // API 2
    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    @Override
    public String getId() {
        return "Gemini"; // Identifier for this service
    }

    @Override
    public String callApi(String finalPrompt) throws IOException {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS) // zyada rakho
                .build();


        // ===== Gemini API ka JSON request body banana =====
        JsonObject textPart = new JsonObject();
        // Prompt ko "text" property me set karte hain
        textPart.addProperty("text", finalPrompt);

        JsonArray partsArray = new JsonArray();
        partsArray.add(textPart); // "parts" array banate hain jisme text part add hota hai

        JsonObject content = new JsonObject();
        content.add("parts", partsArray);  // Content object me parts array add hota hai

        JsonArray contentsArray = new JsonArray();
        contentsArray.add(content); // Contents array me content object add hota hai

        JsonObject requestBody = new JsonObject();
        requestBody.add("contents", contentsArray);  // Request body me "contents" property add hoti hai (Gemini API format)

        // ===== Request body ko HTTP POST body me convert karte hain =====
        RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        // ===== HTTP request banana =====
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Content-Type", "application/json")
                .post(body) // post request
                .build();

        // ===== API call execute karna =====
        Response response = client.newCall(request).execute();

        // Agar response successful nahi hai to error throw karte hain
        if (!response.isSuccessful()) {
            System.out.println("API response: " + response.body().string());
            throw new IOException("Unexpected response code: " + response.code() + " - " + response.message());
        }

        // Response ka body string me lete hain
        String responseBody = response.body().string();
        JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

        // ===== Gemini API ka response parse karna =====
        try {
            String reply = jsonResponse
                    .getAsJsonArray("candidates") // candidates array me AI ke jawab hote hain
                    .get(0).getAsJsonObject()// first candidate
                    .getAsJsonObject("content")   // content object
                    .getAsJsonArray("parts")  // parts array
                    .get(0).getAsJsonObject()  // first part
                    .get("text").getAsString(); // text property se reply nikalte hain
            return reply.trim(); // final answer return
        } catch (Exception e) {
            System.err.println("Error parsing response JSON: " + responseBody);
            throw new IOException("Could not parse the response from the API.", e);
        }
    }
}
