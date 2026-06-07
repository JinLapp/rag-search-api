package com.example.ragsearchapi.vector;

import java.util.List;
import java.util.stream.Collectors;

public final class VectorFormattingUtils {

    private VectorFormattingUtils() {
    }

    public static String toPgVector(List<Double> embedding) {
        return "[" +
                embedding.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(","))
                + "]";
    }
}