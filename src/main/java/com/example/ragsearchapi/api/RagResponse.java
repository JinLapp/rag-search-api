package com.example.ragsearchapi.api;

import java.util.List;

public class RagResponse {

    private String question;
    private String answer;
    private List<RagSource> sources;

    public RagResponse(String question, String answer, List<RagSource> sources) {
        this.question = question;
        this.answer = answer;
        this.sources = sources;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    public List<RagSource> getSources() {
        return sources;
    }
}