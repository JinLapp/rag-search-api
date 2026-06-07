package com.example.ragsearchapi.ionos;

import com.example.ragsearchapi.config.IonosProperties;
import tools.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class IonosChatClient {

    private final WebClient webClient;
    private final IonosProperties ionosProperties;

    public IonosChatClient(WebClient.Builder webClientBuilder,
                           IonosProperties ionosProperties) {
        this.ionosProperties = ionosProperties;
        this.webClient = webClientBuilder
                .baseUrl(ionosProperties.getOpenAiBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + ionosProperties.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public String answer(String question, String context) {
        Map<String, Object> systemMessage = Map.of(
                "role", "system",
                "content", """
                        You are a careful RAG assistant.
                        Answer only from the provided context.
                        If the context does not contain the answer, say that the provided documents do not contain enough information.
                        Keep the answer concise and cite sources using [source: fileName#chunkIndex].
                        """
        );

        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "content", """
                        Question:
                        %s

                        Context:
                        %s
                        """.formatted(question, context)
        );

        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", ionosProperties.getChatModel());
        requestBody.put("messages", List.of(systemMessage, userMessage));
        requestBody.put("temperature", 0.2);
        requestBody.put("max_tokens", 700);

        JsonNode response = webClient.post()
                .uri("/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null) {
            throw new IllegalStateException("Chat response was null");
        }

        JsonNode contentNode = response
                .path("choices")
                .path(0)
                .path("message")
                .path("content");

        if (contentNode.isMissingNode() || contentNode.isNull()) {
            throw new IllegalStateException("Chat response did not contain choices[0].message.content: " + response);
        }

        return contentNode.asText();
    }
}