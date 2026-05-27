package com.jobread.app.services;

import android.content.Context;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.concurrent.TimeUnit;

/**
 * AI service that calls OpenRouter API for cover letter generation,
 * interview prep, and other AI features.
 * Uses a mock response when no API key is configured for demo mode.
 *
 * Get your free API key at: https://openrouter.ai/keys
 */
public class AiService {

    private static final String OPENROUTER_API_URL = "https://openrouter.ai/api/v1/chat/completions";

    // Model to use — you can swap this for any model on OpenRouter:
    // https://openrouter.ai/models
    // Free options: "mistralai/mistral-7b-instruct:free", "google/gemma-3-4b-it:free"
    // Paid options: "openai/gpt-4o-mini", "anthropic/claude-haiku", "meta-llama/llama-3.1-8b-instruct"
    private static final String MODEL = "openrouter/free";

    // Set your OpenRouter API key here (get one free at https://openrouter.ai/keys)
    private static final String API_KEY = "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";

    // Optional: your app's name and URL for OpenRouter usage tracking
    private static final String APP_NAME  = "JobReady";
    private static final String APP_URL   = "https://jobread.app"; // or your site/package

    private final OkHttpClient mClient;

    public AiService() {
        mClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public Single<String> generateCoverLetter(String company, String role,
                                              String jobDescription, String tone) {
        String prompt = buildCoverLetterPrompt(company, role, jobDescription, tone);
        return callApi(prompt).onErrorReturn(e -> getMockCoverLetter(company, role, tone));
    }

    public Single<String> generateInterviewQuestions(String company, String role,
                                                     String jobDescription) {
        String prompt = "Generate 10 likely interview questions for a " + role +
                " position at " + company + ". Include 3 behavioral, 4 technical, " +
                "and 3 culture-fit questions. Job description: " + jobDescription +
                "\n\nFormat each question on a new line starting with the number and type in brackets." +
                " Example: '1. [Technical] Explain your approach to...'";
        return callApi(prompt).onErrorReturn(e -> getMockInterviewQuestions(company, role));
    }

    public Single<String> analyzeJobFit(String jobDescription, String userProfile) {
        String prompt = "Analyze how well this candidate fits the job description. " +
                "Give a score 0-100 and specific feedback.\n\n" +
                "Job: " + jobDescription + "\n\nProfile: " + userProfile;
        return callApi(prompt).onErrorReturn(e -> getMockFitAnalysis());
    }

    private Single<String> callApi(String userMessage) {
        if (API_KEY.isEmpty() || API_KEY.equals("sk-or-v1-YOUR_KEY_HERE")) {
            // Demo mode — return mock after simulated delay
            return Single.just(userMessage)
                    .delay(1500, TimeUnit.MILLISECONDS)
                    .map(msg -> "DEMO_MODE");
        }

        return Single.fromCallable(() -> {
            // Build request body in OpenAI-compatible format (used by OpenRouter)
            JSONObject body = new JSONObject();
            body.put("model", MODEL);
            body.put("max_tokens", 1024);

            JSONArray messages = new JSONArray();
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", userMessage);
            messages.put(message);
            body.put("messages", messages);

            Request request = new Request.Builder()
                    .url(OPENROUTER_API_URL)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .addHeader("Content-Type", "application/json")
                    // Optional headers for OpenRouter analytics/rankings
                    .addHeader("HTTP-Referer", APP_URL)
                    .addHeader("X-Title", APP_NAME)
                    .post(RequestBody.create(body.toString(),
                            MediaType.parse("application/json")))
                    .build();

            try (Response response = mClient.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) {
                    throw new RuntimeException("OpenRouter API error: " + response.code());
                }
                // OpenRouter uses OpenAI-compatible response format:
                // { choices: [ { message: { content: "..." } } ] }
                JSONObject resp = new JSONObject(response.body().string());
                return resp.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");
            }
        }).subscribeOn(Schedulers.io());
    }

    private String buildCoverLetterPrompt(String company, String role,
                                          String jobDescription, String tone) {
        String toneInstructions = "formal and professional";
        if ("conversational".equalsIgnoreCase(tone)) toneInstructions = "warm and conversational";
        if ("bold".equalsIgnoreCase(tone)) toneInstructions = "bold and confident, showing strong personality";

        return "Write a compelling cover letter for a " + role + " position at " + company +
                ". Tone should be " + toneInstructions + ". Job description: " + jobDescription +
                "\n\nWrite a complete 3-paragraph cover letter. Make it specific to " + company +
                " and the role. Do not include date or address lines. Start directly with 'Dear Hiring Manager,'";
    }

    // Mock responses for demo mode
    private String getMockCoverLetter(String company, String role, String tone) {
        return "Dear Hiring Manager,\n\n" +
                "I am writing to express my strong interest in the " + role +
                " position at " + company + ". With my extensive background in software " +
                "engineering and passion for building scalable systems, I am confident " +
                "that I would be a valuable addition to your team.\n\n" +
                "Throughout my career, I have consistently delivered high-impact solutions " +
                "that drive business results. My experience with distributed systems, " +
                "cloud infrastructure, and cross-functional collaboration aligns perfectly " +
                "with what " + company + " is looking for. I am particularly excited about " +
                company + "'s mission and the innovative work happening within the engineering org.\n\n" +
                "I would welcome the opportunity to discuss how my skills and enthusiasm " +
                "can contribute to " + company + "'s continued success. Thank you for " +
                "considering my application.\n\n" +
                "Best regards,\n[Your Name]";
    }

    private String getMockInterviewQuestions(String company, String role) {
        return "1. [Behavioral] Tell me about a time you led a project under tight deadlines. How did you prioritize?\n\n" +
                "2. [Behavioral] Describe a situation where you had to disagree with your manager. What happened?\n\n" +
                "3. [Behavioral] Share an example of a project that failed. What did you learn?\n\n" +
                "4. [Technical] Design a URL shortening service like bit.ly. Walk me through your architecture.\n\n" +
                "5. [Technical] Explain the difference between SQL and NoSQL databases. When would you use each?\n\n" +
                "6. [Technical] How would you implement a rate limiter for an API?\n\n" +
                "7. [Technical] What happens when you type a URL in a browser and press Enter?\n\n" +
                "8. [Culture] Why do you want to work at " + company + " specifically?\n\n" +
                "9. [Culture] How do you stay up to date with new technologies?\n\n" +
                "10. [Culture] Where do you see yourself in 5 years, and how does this role fit into that vision?";
    }

    private String getMockFitAnalysis() {
        return "Match Score: 82/100\n\nStrengths:\n• Strong system design background\n" +
                "• Excellent communication skills\n• Relevant tech stack experience\n\n" +
                "Areas to Highlight:\n• Emphasize your distributed systems work\n" +
                "• Mention any ML/AI exposure\n• Quantify impact in previous roles\n\n" +
                "Potential Gaps:\n• Limited cloud-native experience mentioned\n" +
                "• Consider brushing up on Kubernetes";
    }
}