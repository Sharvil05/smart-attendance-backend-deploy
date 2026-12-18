
package com.attendance.service;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtException;
import com.attendance.dto.FaceDetection;
import org.opencv.core.Mat;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

@Service
public class FaceRegistrationService {

    private final FaceDetectionService faceDetectionService;
    private final FaceAlignmentService faceAlignmentService;
    private final FaceRecognitionService faceRecognitionService;
    private final FaceEncryptionService faceEncryptionService;
    private final ObjectMapper objectMapper;

public FaceRegistrationService(
        FaceDetectionService faceDetectionService,
        FaceAlignmentService faceAlignmentService,
        FaceRecognitionService faceRecognitionService,
        FaceEncryptionService faceEncryptionService,
        ObjectMapper objectMapper
) {
    this.faceDetectionService = faceDetectionService;
    this.faceAlignmentService = faceAlignmentService;
    this.faceRecognitionService = faceRecognitionService;
    this.faceEncryptionService = faceEncryptionService;
    this.objectMapper = objectMapper;
}

    public float[] generateFaceEmbedding(Mat originalImage)
            throws OrtException {

        List<FaceDetection> faces =
                faceDetectionService.detectFaces(originalImage);

        if (faces.isEmpty()) {
            throw new IllegalArgumentException(
                    "No face detected"
            );
        }

        if (faces.size() > 1) {
            throw new IllegalArgumentException(
                    "Multiple faces detected"
            );
        }

        FaceDetection face = faces.get(0);

        Mat alignedFace = null;

        try {
            alignedFace = faceAlignmentService.alignFace(
                    originalImage,
                    face.getLandmarks()
            );

            float[] preprocessed =
                    faceRecognitionService.preprocessAlignedFace(
                            alignedFace
                    );

            try (OnnxTensor tensor =
                         faceRecognitionService.createRecognitionTensor(
                                 preprocessed
                         )) {

                float[] embedding =
                        faceRecognitionService.generateEmbedding(tensor);

                return faceRecognitionService.normalizeEmbedding(
                        embedding
                );
            }

        } finally {
            if (alignedFace != null) {
                alignedFace.release();
            }
        }
    }

    public String generateEncryptedFaceEmbedding(Mat originalImage)
        throws Exception {

    float[] embedding = generateFaceEmbedding(originalImage);

    String embeddingJson =
            objectMapper.writeValueAsString(embedding);

    return faceEncryptionService.encrypt(embeddingJson);
}
}
