package com.studyflow.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyflow.entity.AiMessage;
import com.studyflow.entity.User;
import com.studyflow.repository.AiMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private final AiMessageRepository aiMessageRepository;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public AiService(AiMessageRepository aiMessageRepository,
                     ObjectMapper objectMapper,
                     @Value("${openai.api.key:}") String apiKey,
                     @Value("${openai.model:gpt-4o-mini}") String model) {
        this.aiMessageRepository = aiMessageRepository;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .build();
    }

    @Transactional(readOnly = true)
    public List<AiMessage> history(User user) {
        return aiMessageRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional
    public AiMessage ask(String question, User user) {
        String answer = generateAnswer(question);
        AiMessage message = new AiMessage();
        message.setQuestion(question.trim());
        message.setAnswer(answer);
        message.setUser(user);
        return aiMessageRepository.save(message);
    }

    private String generateAnswer(String question) {
        if (apiKey.isBlank()) {
            return "AI Tutor placeholder: break the problem into what is known, what is asked, and the next small step. "
                    + "When you add an OpenAI API key in application.properties, this page will return live tutoring responses.";
        }

        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "input", List.of(
                            Map.of(
                                    "role", "system",
                                    "content", "You are StudyFlow AI Tutor. Help high school students learn by explaining concepts step by step. Do not simply give final answers when a hint would teach better."
                            ),
                            Map.of(
                                    "role", "user",
                                    "content", question
                            )
                    )
            );

            String response = restClient.post()
                    .uri("/responses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + apiKey)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            return extractText(response);
        } catch (Exception ex) {
            return "AI Tutor is temporarily unavailable. Try again later, or check the OpenAI API key and network connection.";
        }
    }

    private String extractText(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        StringBuilder builder = new StringBuilder();
        collectOutputText(root, builder);
        String text = builder.toString().trim();
        return text.isBlank() ? "I could not generate a response for that question." : text;
    }

    private void collectOutputText(JsonNode node, StringBuilder builder) {
        if (node == null || node.isNull()) {
            return;
        }
        if (node.isObject()) {
            JsonNode type = node.get("type");
            JsonNode text = node.get("text");
            if (type != null && "output_text".equals(type.asText()) && text != null) {
                builder.append(text.asText()).append("\n\n");
            }
            node.fields().forEachRemaining(entry -> collectOutputText(entry.getValue(), builder));
            return;
        }
        if (node.isArray()) {
            node.forEach(child -> collectOutputText(child, builder));
        }
    }
}
