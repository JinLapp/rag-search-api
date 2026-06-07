package com.example.ragsearchapi.vector;

public class SearchResultRow {

    private final String fileName;
    private final String sourcePath;
    private final int chunkIndex;
    private final String snippetText;
    private final double distance;

    public SearchResultRow(String fileName,
                           String sourcePath,
                           int chunkIndex,
                           String snippetText,
                           double distance) {
        this.fileName = fileName;
        this.sourcePath = sourcePath;
        this.chunkIndex = chunkIndex;
        this.snippetText = snippetText;
        this.distance = distance;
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

    public String getSnippetText() {
        return snippetText;
    }

    public double getDistance() {
        return distance;
    }
}