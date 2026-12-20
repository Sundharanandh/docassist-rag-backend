package com.example.docassist_ai.util;

public class VectorUtils {
    public static double cosineSimilarity(float[] a, float[] b) {

        if (a.length != b.length) {
            throw new IllegalArgumentException("Vector dimensions must match");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += (double) a[i] * b[i];

            normA += (double) a[i] * a[i];

            normB += (double) b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            throw new IllegalArgumentException("Cannot compare zero vectors");
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}