package com.example.ragsearchapi.ionos;

import com.example.ragsearchapi.config.IonosProperties;
import tools.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class IonosEmbeddingClient {

    private static final Logger log = LoggerFactory.getLogger(IonosEmbeddingClient.class);

    private final WebClient webClient;
    private final IonosProperties ionosProperties;

    public IonosEmbeddingClient(WebClient.Builder webClientBuilder,
                                IonosProperties ionosProperties) {
        this.ionosProperties = ionosProperties;
        this.webClient = webClientBuilder
                .baseUrl(ionosProperties.getOpenAiBaseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + ionosProperties.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public List<Double> embed(String text) {
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", ionosProperties.getEmbeddingModel());
        requestBody.put("input", text);
        requestBody.put("encoding_format", "float");

        JsonNode response = webClient.post()
                .uri("/embeddings")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null) {
            throw new IllegalStateException("Embedding response was null");
        }

        JsonNode embeddingNode = response.path("data").path(0).path("embedding");

        if (embeddingNode.isArray()) {
            return parseFloatArrayEmbedding(embeddingNode);
        }

        if (embeddingNode.isTextual()) {
            log.warn("Received textual embedding. Decoding base64 float32.");
            return parseBase64Float32Embedding(embeddingNode.asText());
        }

        throw new IllegalStateException("Unsupported embedding response shape: " + embeddingNode);
    }

    private List<Double> parseFloatArrayEmbedding(JsonNode embeddingNode) {
        List<Double> result = new ArrayList<>();
        for (JsonNode valueNode : embeddingNode) {
            result.add(valueNode.asDouble());
        }
        return result;
    }

    private List<Double> parseBase64Float32Embedding(String encoded) {
        byte[] bytes = Base64.getDecoder().decode(encoded);

        if (bytes.length % Float.BYTES != 0) {
            throw new IllegalStateException("Invalid base64 embedding byte length: " + bytes.length);
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        List<Double> result = new ArrayList<>(bytes.length / Float.BYTES);

        while (buffer.remaining() >= Float.BYTES) {
            result.add((double) buffer.getFloat());
        }

        return result;
    }
}