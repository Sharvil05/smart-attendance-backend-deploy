
package com.attendance.service;

import com.attendance.dto.FaceDetection;
import com.attendance.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.opencv.core.Mat;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FaceAttendanceVerificationService {

    private final FaceImageService faceImageService;
    private final FaceRegistrationService faceRegistrationService;
    private final FaceEncryptionService faceEncryptionService;
    private final FaceMatchingService faceMatchingService;
    private final ObjectMapper objectMapper;

    private final FaceDetectionService faceDetectionService;
    private final FaceLivenessService faceLivenessService;

    public FaceAttendanceVerificationService(
            FaceImageService faceImageService,
            FaceRegistrationService faceRegistrationService,
            FaceEncryptionService faceEncryptionService,
            FaceMatchingService faceMatchingService,
            ObjectMapper objectMapper,
            FaceDetectionService faceDetectionService,
            FaceLivenessService faceLivenessService
    ) {
        this.faceImageService = faceImageService;
        this.faceRegistrationService = faceRegistrationService;
        this.faceEncryptionService = faceEncryptionService;
        this.faceMatchingService = faceMatchingService;
        this.objectMapper = objectMapper;
        this.faceDetectionService = faceDetectionService;
        this.faceLivenessService = faceLivenessService;
    }

    public double verifyFace(User student, byte[] liveImageBytes)
            throws Exception {

        if (student == null) {
            throw new IllegalArgumentException("Student not found");
        }

        String encryptedEmbedding =
                student.getFaceEmbeddingEncrypted();

        if (encryptedEmbedding == null ||
                encryptedEmbedding.isBlank()) {
            throw new IllegalArgumentException(
                    "Student has no registered face data"
            );
        }

        Mat liveImage =
                faceImageService.decodeImage(liveImageBytes);

        try {
            faceImageService.validateImage(liveImage);

            float[] liveEmbedding =
                    faceRegistrationService.generateFaceEmbedding(
                            liveImage
                    );

            String registeredEmbeddingJson =
                    faceEncryptionService.decrypt(encryptedEmbedding);

            float[] registeredEmbedding =
                    objectMapper.readValue(
                            registeredEmbeddingJson,
                            float[].class
                    );

            return faceMatchingService.calculateCosineSimilarity(
                    registeredEmbedding,
                    liveEmbedding
            );

        } finally {
            liveImage.release();
        }
    }
    public float[] checkLiveness(byte[] liveImageBytes) throws Exception {

        Mat liveImage = faceImageService.decodeImage(liveImageBytes);

        try {
            faceImageService.validateImage(liveImage);

            var faces = faceDetectionService.detectFaces(liveImage);

            if (faces == null || faces.size() != 1) {
                throw new IllegalArgumentException(
                        "Exactly one face must be visible for liveness verification."
                );
            }

            return faceLivenessService.predictScores(
                    liveImage,
                    faces.get(0)
            );

        } finally {
            liveImage.release();
        }
    }

    public Map<String, Double> validateFaceImageQuality(byte[] imageBytes) {
        Mat image = faceImageService.decodeImage(imageBytes);
        try {
            return faceImageService.validateFaceImageQuality(image);
        } finally {
            image.release();
        }
    }

    /**
     * Multi-frame active landmark liveness check verifying genuine facial pose movement
     * between the primary frame and challenge frame alongside face match & anti-spoofing.
     */
    public Map<String, Object> verifyActiveMotionChallenge(
            User student,
            byte[] primaryImageBytes,
            byte[] challengeImageBytes,
            String challengeType,
            double matchThreshold,
            double liveThreshold) throws Exception {

        if (challengeImageBytes == null || challengeImageBytes.length == 0) {
            throw new IllegalArgumentException("Active liveness challenge frame is missing.");
        }

        Mat primaryMat = faceImageService.decodeImage(primaryImageBytes);
        Mat challengeMat = faceImageService.decodeImage(challengeImageBytes);

        try {
            faceImageService.validateFaceImageQuality(challengeMat);

            List<FaceDetection> primaryFaces = faceDetectionService.detectFaces(primaryMat);
            List<FaceDetection> challengeFaces = faceDetectionService.detectFaces(challengeMat);

            if (primaryFaces.size() != 1 || challengeFaces.size() != 1) {
                throw new IllegalArgumentException(
                        "Exactly one face must remain visible throughout the live motion check.");
            }

            double primaryRatio = computeNoseOffsetRatio(primaryFaces.get(0));
            double challengeRatio = computeNoseOffsetRatio(challengeFaces.get(0));
            double yawDelta = Math.abs(challengeRatio - primaryRatio);

            double challengeSimilarity = verifyFace(student, challengeImageBytes);
            if (!Double.isFinite(challengeSimilarity) || challengeSimilarity < matchThreshold) {
                throw new IllegalStateException("Face identity changed during the active liveness challenge.");
            }

            float[] challengeLiveScores = faceLivenessService.predictScores(challengeMat, challengeFaces.get(0));
            float liveScore = challengeLiveScores[FaceLivenessService.LIVE_CLASS];
            if (!Float.isFinite(liveScore) || liveScore < liveThreshold) {
                throw new IllegalStateException("Active liveness frame failed anti-spoofing verification.");
            }

            if (yawDelta < 0.055) {
                throw new IllegalStateException(
                        "No head movement detected for challenge (" + challengeType + "). Please turn slightly and retry.");
            }

            return Map.of(
                    "verified", true,
                    "challengeType", challengeType != null ? challengeType : "HEAD_TURN",
                    "yawDelta", Math.round(yawDelta * 1000.0) / 1000.0,
                    "challengeSimilarity", Math.round(challengeSimilarity * 1000.0) / 1000.0,
                    "challengeLiveScore", Math.round(liveScore * 1000.0) / 1000.0
            );
        } finally {
            primaryMat.release();
            challengeMat.release();
        }
    }

    private double computeNoseOffsetRatio(FaceDetection face) {
        float[][] lm = face.getLandmarks();
        if (lm == null || lm.length < 3) {
            throw new IllegalArgumentException("Facial landmarks unavailable for motion verification.");
        }
        double leftEyeX = lm[0][0];
        double rightEyeX = lm[1][0];
        double noseX = lm[2][0];
        double eyeDist = Math.abs(rightEyeX - leftEyeX);
        if (eyeDist < 8.0) {
            throw new IllegalArgumentException("Face too far from camera for active landmark liveness.");
        }
        double eyeMidX = (leftEyeX + rightEyeX) / 2.0;
        return (noseX - eyeMidX) / eyeDist;
    }
}
