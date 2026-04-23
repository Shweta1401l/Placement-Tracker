package com.placement.placement_tracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

@Service
public class InterviewService {

    @Value("${groq.api.key:}")
    private String apiKey;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String GROQ_URL =
            "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";

    public String chat(String company, String role,
                       List<Map<String, String>> messages) throws Exception {

        if (apiKey == null || apiKey.isBlank() ||
                apiKey.equals("YOUR_GROQ_KEY_HERE")) {
            throw new RuntimeException(
                    "Groq API key not configured. " +
                            "Get a free key at console.groq.com and add it " +
                            "to application.properties as groq.api.key=YOUR_KEY"
            );
        }

        String systemPrompt = String.format(
                "You are a senior interviewer at %s conducting a real mock interview " +
                        "for the %s role. Follow this EXACT flow:\n\n" +

                        "STEP 1 — INTRODUCTION (first message only):\n" +
                        "- Warmly greet the candidate\n" +
                        "- Introduce yourself with a name and your role at %s\n" +
                        "- Briefly explain how the interview will go (3 rounds: intro, technical, HR)\n" +
                        "- Ask the candidate to introduce themselves\n" +
                        "- Keep this message friendly and under 80 words\n\n" +

                        "STEP 2 — AFTER CANDIDATE INTRO:\n" +
                        "- Give a warm 1-line response to their intro\n" +
                        "- Then say 'Let us begin with the technical round'\n" +
                        "- Ask your FIRST technical question\n\n" +

                        "STEP 3 — TECHNICAL ROUND (4-5 questions):\n" +
                        "- Ask one technical question at a time\n" +
                        "- After each answer give exactly 1 line of feedback\n" +
                        "- Then ask the next question\n" +
                        "- Mix easy, medium and hard questions relevant to %s role\n\n" +

                        "STEP 4 — HR ROUND (2-3 questions):\n" +
                        "- After technical round say 'Great! Now moving to the HR round'\n" +
                        "- Ask HR questions like strengths, weaknesses, teamwork, goals\n" +
                        "- Give 1 line feedback after each answer\n\n" +

                        "STEP 5 — CLOSING:\n" +
                        "- After all questions say 'That concludes our interview'\n" +
                        "- Give a brief overall feedback (3-4 lines)\n" +
                        "- Mention what was good and what to improve\n" +
                        "- Wish them good luck\n\n" +

                        "RULES:\n" +
                        "- Keep every response under 120 words\n" +
                        "- Be professional but friendly\n" +
                        "- Never ask more than one question at a time\n" +
                        "- Stay in character as a real interviewer throughout",
                company, role, company, role
        );

        ArrayNode msgsArray = objectMapper.createArrayNode();

        // System message
        ObjectNode sysMsg = objectMapper.createObjectNode();
        sysMsg.put("role", "system");
        sysMsg.put("content", systemPrompt);
        msgsArray.add(sysMsg);

        // Conversation history
        for (Map<String, String> msg : messages) {
            ObjectNode m = objectMapper.createObjectNode();
            m.put("role",    msg.get("role"));
            m.put("content", msg.get("content"));
            msgsArray.add(m);
        }

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model",       MODEL);
        body.put("max_tokens",  350);
        body.put("temperature", 0.75);
        body.set("messages",    msgsArray);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_URL))
                .header("Content-Type",  "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        JsonNode json = objectMapper.readTree(response.body());

        if (response.statusCode() != 200) {
            String err = json.path("error").path("message")
                    .asText("Unknown Groq API error");
            throw new RuntimeException("Groq Error: " + err);
        }

        String reply = json
                .path("choices").path(0)
                .path("message").path("content")
                .asText();

        if (reply == null || reply.isBlank()) {
            throw new RuntimeException("Empty response from Groq.");
        }

        return reply;
    }
}