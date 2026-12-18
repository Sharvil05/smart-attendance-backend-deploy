
package com.attendance.service;

import org.springframework.stereotype.Service;

@Service
public class FaceMatchingService {

    public double calculateCosineSimilarity(
            float[] embedding1,
            float[] embedding2
    ) {
        if (embedding1 == null || embedding2 == null
                || embedding1.length != 512
                || embedding2.length != 512) {
            throw new IllegalArgumentException(
                    "Both embeddings must contain 512 values"
            );
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < embedding1.length; i++) {
            dotProduct += embedding1[i] * embedding2[i];
            norm1 += embedding1[i] * embedding1[i];
            norm2 += embedding2[i] * embedding2[i];
        }

        if (norm1 == 0.0 || norm2 == 0.0) {
            throw new IllegalArgumentException(
                    "Embedding cannot be zero"
            );
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
