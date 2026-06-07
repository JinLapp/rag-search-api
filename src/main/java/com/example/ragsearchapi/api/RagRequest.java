package com.example.ragsearchapi.api;

import jakarta.validation.constraints.NotBlank;

public class RagRequest {

    @NotBlank
    private String question;

    private Integer topK;

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public Integer getTopK() {
        return topK;
    }

    public void setTopK(Integer topK) {
        this.topK = topK;
    }
}