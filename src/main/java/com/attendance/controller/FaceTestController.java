// package com.attendance.controller;


// import com.attendance.service.FaceEncryptionService;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import java.util.Map;

// @RestController
// @RequestMapping("/api/face-test")
// public class FaceTestController {

//     private final FaceEncryptionService faceEncryptionService;

//     public FaceTestController(FaceEncryptionService faceEncryptionService) {
//         this.faceEncryptionService = faceEncryptionService;
//     }

//     @GetMapping("/encryption")
//     public Map<String, Object> testEncryption() {

//         boolean result = faceEncryptionService.testEncryption();

//         return Map.of(
//                 "encryptionWorking", result,
//                 "message", result
//                         ? "Encryption and decryption successful"
//                         : "Encryption test failed"
//         );
//     }
// }

package com.attendance.controller;

import com.attendance.service.FaceEncryptionService;
import com.attendance.service.FaceImageService;
import com.attendance.service.FaceMatchingService;
import com.attendance.dto.FaceDetection;
import com.attendance.service.FaceDetectionService;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import org.opencv.core.Mat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import com.attendance.dto.FaceDetection;

import java.util.ArrayList;
import java.util.List;
import com.attendance.service.FaceAlignmentService;
import com.attendance.service.FaceRecognitionService;
import com.attendance.service.FaceStorageService;
import com.attendance.service.FaceLivenessService;

@RestController
@RequestMapping("/api/face-test")
public class FaceTestController {

    private final FaceEncryptionService faceEncryptionService;
    private final FaceImageService faceImageService;
    private final FaceDetectionService faceDetectionService;
    private final FaceAlignmentService faceAlignmentService;
    private final FaceRecognitionService faceRecognitionService;
    private final FaceMatchingService faceMatchingService;
    private final FaceStorageService faceStorageService;
    private final FaceLivenessService faceLivenessService;


public FaceTestController(
        FaceEncryptionService faceEncryptionService,
        FaceImageService faceImageService,
        FaceDetectionService faceDetectionService,
        FaceAlignmentService faceAlignmentService,
        FaceRecognitionService faceRecognitionService,
        FaceMatchingService faceMatchingService,
        FaceStorageService faceStorageService,
        FaceLivenessService faceLivenessService

) {
    this.faceEncryptionService = faceEncryptionService;
    this.faceImageService = faceImageService;
    this.faceDetectionService = faceDetectionService;
    this.faceAlignmentService = faceAlignmentService;
    this.faceRecognitionService = faceRecognitionService;
    this.faceMatchingService=faceMatchingService;
    this.faceStorageService = faceStorageService;
    this.faceLivenessService = faceLivenessService;
}

    @GetMapping("/encryption")
    public Map<String, Object> testEncryption() {

        boolean result = faceEncryptionService.testEncryption();

        return Map.of(
                "encryptionWorking", result,
                "message", result
                        ? "Encryption and decryption successful"
                        : "Encryption test failed"
        );
    }

 
@PostMapping(
        value = "/detect",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
)
public Map<String, Object> testFaceDetection(
        @RequestParam("image1") MultipartFile image1,
        @RequestParam("image2") MultipartFile image2
) throws Exception {

    float[] embedding1 = generateFaceEmbedding(image1);
    float[] embedding2 = generateFaceEmbedding(image2);

    double similarity =
            faceMatchingService.calculateCosineSimilarity(
                    embedding1,
                    embedding2
            );

    System.out.println("Face 1 embedding: " + embedding1.length);
    System.out.println("Face 2 embedding: " + embedding2.length);
    System.out.println("Cosine similarity: " + similarity);

    return Map.of(
            "success", true,
            "message", "Face comparison completed",
            "embeddingDimensions", embedding1.length,
            "cosineSimilarity", similarity
    );
}

private float[] generateFaceEmbedding(MultipartFile file)
        throws Exception {

    if (file == null || file.isEmpty()) {
        throw new IllegalArgumentException("Please upload both images");
    }

    if (file.getSize() > 5 * 1024 * 1024) {
        throw new IllegalArgumentException("Each image must be under 5 MB");
    }

    Mat image = faceImageService.decodeImage(file.getBytes());

    try {
        faceImageService.validateImage(image);
        faceDetectionService.validateInputImage(image);

        Mat resized = faceDetectionService.resizeImage(image);

        try {
            Mat rgb = faceDetectionService.convertBgrToRgb(resized);

            try {
                float[] normalized =
                        faceDetectionService.normalizeImage(rgb);

                try (OnnxTensor tensor =
                             faceDetectionService.createInputTensor(normalized);
                     OrtSession.Result result =
                             faceDetectionService.runDetection(tensor)) {

                    List<FaceDetection> detections =
                            faceDetectionService.decodeDetections(result, 0.50f);

                    List<FaceDetection> finalDetections =
                            faceDetectionService.applyNms(detections, 0.40f);

                    finalDetections =
                            faceDetectionService.mapDetectionsToOriginalImage(
                                    finalDetections,
                                    image.cols(),
                                    image.rows()
                            );

                    if (finalDetections.size() != 1) {
                        throw new IllegalArgumentException(
                                "Each image must contain exactly one detectable face"
                        );
                    }

                    FaceDetection face = finalDetections.get(0);

                    Mat alignedFace = faceAlignmentService.alignFace(
                            image,
                            face.getLandmarks()
                    );

                    try {
                        float[] normalizedFace =
                                faceRecognitionService.preprocessAlignedFace(
                                        alignedFace
                                );

                        try (OnnxTensor recognitionTensor =
                                     faceRecognitionService.createRecognitionTensor(
                                             normalizedFace
                                     )) {

                            float[] rawEmbedding =
                                    faceRecognitionService.generateEmbedding(
                                            recognitionTensor
                                    );

                            return faceRecognitionService.normalizeEmbedding(
                                    rawEmbedding
                            );
                        }

                    } finally {
                        alignedFace.release();
                    }
                }

            } finally {
                rgb.release();
            }

        } finally {
            resized.release();
        }

    } finally {
        image.release();
    }
}


@PostMapping(
        value = "/store-image",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
)
public Map<String, Object> testStoreFaceImage(
        @RequestParam("image") MultipartFile file,
        @RequestParam("userId") String userId
) throws Exception {

    if (file == null || file.isEmpty()) {
        throw new IllegalArgumentException("Please upload an image");
    }

    if (file.getSize() > 5 * 1024 * 1024) {
        throw new IllegalArgumentException("Image must be under 5 MB");
    }

Mat image = faceImageService.decodeImage(file.getBytes());

try {
    faceImageService.validateImage(image);

    List<FaceDetection> faces =
            faceDetectionService.detectFaces(image);

    if (faces.size() == 0) {
        throw new IllegalArgumentException(
                "No face detected. Please upload a clear face image."
        );
    }

    if (faces.size() > 1) {
        throw new IllegalArgumentException(
                "Multiple faces detected. Please upload an image containing only your face."
        );
    }

}  catch (IllegalArgumentException e) {
    throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            e.getMessage()
    );
} finally {
    image.release();
}


    String savedPath =
            faceStorageService.saveFaceImage(file, userId);

    return Map.of(
            "success", true,
            "message", "Face image saved successfully",
            "saved", true
    );
}


@PostMapping(
        value = "/liveness",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
)
public Map<String, Object> testLiveness(
        @RequestParam("image") MultipartFile file
) throws Exception {

    if (file == null || file.isEmpty()) {
        throw new IllegalArgumentException("Please upload an image.");
    }

    if (file.getSize() > 5 * 1024 * 1024) {
        throw new IllegalArgumentException("Image must be under 5 MB.");
    }

    Mat image = faceImageService.decodeImage(file.getBytes());

    try {
        faceImageService.validateImage(image);

        List<FaceDetection> faces =
                faceDetectionService.detectFaces(image);

        if (faces.size() != 1) {
            throw new IllegalArgumentException(
                    "Image must contain exactly one face."
            );
        }

        float[] scores = faceLivenessService.predictScores(
                image,
                faces.get(0)
        );

        return Map.of(
                "success", true,
                "message", "Liveness inference completed.",
                "liveClassIndex", FaceLivenessService.LIVE_CLASS,
                "liveScore", scores[FaceLivenessService.LIVE_CLASS],
                "class0Score", scores[0],
                "class1Score", scores[1],
                "class2Score", scores[2],
                "scoreSum", scores[0] + scores[1] + scores[2]
        );

    } finally {
        image.release();
    }
}


}