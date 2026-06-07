package com.example.ragsearchapi.service;

import com.example.ragsearchapi.api.RagResponse;
import com.example.ragsearchapi.api.RagSource;
import com.example.ragsearchapi.config.RagProperties;
import com.example.ragsearchapi.ionos.IonosChatClient;
import com.example.ragsearchapi.ionos.IonosEmbeddingClient;
import com.example.ragsearchapi.vector.PgVectorSearchRepository;
import com.example.ragsearchapi.vector.SearchResultRow;
import com.example.ragsearchapi.vector.VectorFormattingUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private final IonosEmbeddingClient embeddingClient;
    private final IonosChatClient chatClient;
    private final PgVectorSearchRepository searchRepository;
    private final RagProperties ragProperties;

    public RagService(IonosEmbeddingClient embeddingClient,
                      IonosChatClient chatClient,
                      PgVectorSearchRepository searchRepository,
                      RagProperties ragProperties) {
        this.embeddingClient = embeddingClient;
        this.chatClient = chatClient;
        this.searchRepository = searchRepository;
        this.ragProperties = ragProperties;
    }

    public RagResponse answer(String question, Integer requestedTopK) {
        int topK = normalizeTopK(requestedTopK);

        List<Double> queryEmbedding = embeddingClient.embed(question);
        String queryVector = VectorFormattingUtils.toPgVector(queryEmbedding);

        List<SearchResultRow> rows = searchRepository.searchSimilar(queryVector, topK);

        String context = buildContext(rows);
        String answer = chatClient.answer(question, context);

        List<RagSource> sources = rows.stream()
                .map(row -> new RagSource(
                        row.getFileName(),
                        row.getSourcePath(),
                        row.getChunkIndex(),
                        row.getDistance(),
                        row.getSnippetText()
                ))
                .toList();

        return new RagResponse(question, answer, sources);
    }

    private int normalizeTopK(Integer requestedTopK) {
        if (requestedTopK == null) {
            return ragProperties.getDefaultTopK();
        }

        if (requestedTopK < 1) {
            return ragProperties.getDefaultTopK();
        }

        return Math.min(requestedTopK, ragProperties.getMaxTopK());
    }

    private String buildContext(List<SearchResultRow> rows) {
        StringBuilder context = new StringBuilder();

        for (SearchResultRow row : rows) {
            String sourceHeader = "[source: %s#%d, distance=%.5f]%n"
                    .formatted(row.getFileName(), row.getChunkIndex(), row.getDistance());

            String block = sourceHeader + row.getSnippetText() + "\n\n";

            if (context.length() + block.length() > ragProperties.getMaxContextChars()) {
                break;
            }

            context.append(block);
        }

        return context.toString();
    }

    public List<RagSource> searchOnly(String question, Integer requestedTopK) {
        int topK = normalizeTopK(requestedTopK);

        List<Double> queryEmbedding = embeddingClient.embed(question);
        String queryVector = VectorFormattingUtils.toPgVector(queryEmbedding);

        return searchRepository.searchSimilar(queryVector, topK)
                .stream()
                .map(row -> new RagSource(
                        row.getFileName(),
                        row.getSourcePath(),
                        row.getChunkIndex(),
                        row.getDistance(),
                        row.getSnippetText()
                ))
                .toList();
    }

}