package com.example.ragsearchapi.api;

public class RagSource {

    private String fileName;
    private String sourcePath;
    private int chunkIndex;
    private double distance;
    private String snippetText;

    public RagSource(String fileName,
                     String sourcePath,
                     int chunkIndex,
                     double distance,
                     String snippetText) {
        this.fileName = fileName;
        this.sourcePath = sourcePath;
        this.chunkIndex = chunkIndex;
        this.distance = distance;
        this.snippetText = snippetText;
    }

    public String getFileName() {
        return fileName;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public double getDistance() {
        return distance;
    }

    public String getSnippetText() {
        return snippetText;
    }
}