// package com.attendance.service;


// import ai.onnxruntime.OrtSession;
// import jakarta.annotation.PostConstruct;

// import org.springframework.stereotype.Service;

// @Service
// public class FaceDetectionService {

//     private final FaceModelService faceModelService;

//     public FaceDetectionService(FaceModelService faceModelService) {
//         this.faceModelService = faceModelService;
//     }

//     public OrtSession getDetectionSession() {
//         return faceModelService.getDetectionSession();
//     }

//     @PostConstruct
//     public void checkModelAvailability() {

//         if (getDetectionSession() == null) {
//             throw new IllegalStateException(
//                     "Face detection model is not loaded!"
//             );
//         }

//         System.out.println(
//                 "FaceDetectionService connected to ONNX model successfully!"
//         );
//     }
// }



package com.attendance.service;

import ai.onnxruntime.OrtSession;
import org.opencv.core.Mat;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtException;
import java.nio.FloatBuffer;

import java.util.Map;
import ai.onnxruntime.OnnxValue;


import com.attendance.dto.FaceDetection;
import java.util.ArrayList;
import java.util.List;


@Service
public class FaceDetectionService {

    private final FaceModelService faceModelService;

    private static final int DETECTOR_WIDTH = 640;
    private static final int DETECTOR_HEIGHT = 640;

    private static final float INPUT_MEAN = 127.5f;
    private static final float INPUT_STD = 128.0f;

    private static final int[] FEATURE_STRIDES = {8, 16, 32};
    private static final int NUM_ANCHORS = 2;

    public FaceDetectionService(FaceModelService faceModelService) {
        this.faceModelService = faceModelService;
    }

    public OrtSession getDetectionSession() {
        return faceModelService.getDetectionSession();
    }

    @PostConstruct
    public void checkModelAvailability() {

        if (getDetectionSession() == null) {
            throw new IllegalStateException(
                    "Face detection model is not loaded!"
            );
        }

        System.out.println(
                "FaceDetectionService connected to ONNX model successfully!"
        );
    }

    public void validateInputImage(Mat image) {

        if (image == null || image.empty()) {
            throw new IllegalArgumentException(
                    "Invalid image provided for face detection"
            );
        }

        System.out.println(
                "Face detection received image: "
                        + image.cols() + "x" + image.rows()
        );
    }



public Mat resizeImage(Mat image) {

    validateInputImage(image);

    double scale = Math.min(
            (double) DETECTOR_WIDTH / image.cols(),
            (double) DETECTOR_HEIGHT / image.rows()
    );

    int newWidth = (int) Math.round(image.cols() * scale);
    int newHeight = (int) Math.round(image.rows() * scale);

    Mat resized = new Mat();

    Imgproc.resize(
            image,
            resized,
            new Size(newWidth, newHeight)
    );

    Mat padded = Mat.zeros(
            DETECTOR_HEIGHT,
            DETECTOR_WIDTH,
            image.type()
    );

    Mat destination = padded.submat(
            0,
            newHeight,
            0,
            newWidth
    );

    resized.copyTo(destination);

    destination.release();
    resized.release();

    return padded;
}


public Mat convertBgrToRgb(Mat image) {

    if (image == null || image.empty()) {
        throw new IllegalArgumentException(
                "Invalid image for color conversion"
        );
    }

    Mat rgbImage = new Mat();

    Imgproc.cvtColor(
            image,
            rgbImage,
            Imgproc.COLOR_BGR2RGB
    );

    return rgbImage;
}

public float[] normalizeImage(Mat image) {

    if (image == null || image.empty()) {
        throw new IllegalArgumentException(
                "Invalid image for normalization"
        );
    }

    int width = image.cols();
    int height = image.rows();
    int channels = image.channels();

    if (channels != 3) {
        throw new IllegalArgumentException(
                "Expected 3-channel RGB image"
        );
    }

    float[] normalized = new float[3 * height * width];

    byte[] pixels = new byte[height * width * channels];

    image.get(0, 0, pixels);

    for (int y = 0; y < height; y++) {

        for (int x = 0; x < width; x++) {

            int pixelIndex = (y * width + x) * 3;

            for (int c = 0; c < 3; c++) {

                int unsignedValue = pixels[pixelIndex + c] & 0xFF;

                float value =
                        (unsignedValue - INPUT_MEAN) / INPUT_STD;

                int tensorIndex =
                        c * height * width + y * width + x;

                normalized[tensorIndex] = value;
            }
        }
    }

    return normalized;
}

public OnnxTensor createInputTensor(
        float[] normalizedImage
) throws OrtException {

    int expectedSize =
            3 * DETECTOR_HEIGHT * DETECTOR_WIDTH;

    if (normalizedImage == null
            || normalizedImage.length != expectedSize) {

        throw new IllegalArgumentException(
                "Invalid normalized image tensor size"
        );
    }

    FloatBuffer buffer = FloatBuffer.wrap(normalizedImage);

    long[] shape = {
            1,
            3,
            DETECTOR_HEIGHT,
            DETECTOR_WIDTH
    };

    return OnnxTensor.createTensor(
            faceModelService.getEnvironment(),
            buffer,
            shape
    );
}

public OrtSession.Result runDetection(
        OnnxTensor inputTensor
) throws OrtException {

    if (inputTensor == null) {
        throw new IllegalArgumentException(
                "Input tensor cannot be null"
        );
    }

    return getDetectionSession().run(
            Map.of("input.1", inputTensor)
    );
}



public void printDetectionResults(OrtSession.Result result)
        throws OrtException {

    for (Map.Entry<String, OnnxValue> output : result) {

        Object value = output.getValue().getValue();

        System.out.println("Output Name: " + output.getKey());
        System.out.println("Java Data Type: " + value.getClass().getName());

        if (value.getClass().isArray()) {
            System.out.println("Array Length: "
                    + java.lang.reflect.Array.getLength(value));
        }

        System.out.println("-----------------------------");
    }

    System.out.println("Total Outputs: " + result.size());
}


public List<FaceDetection> decodeDetections(
        OrtSession.Result result,
        float confidenceThreshold
) throws OrtException {

    List<FaceDetection> detections = new ArrayList<>();

    String[] scoreNames = {"448", "471", "494"};
    String[] bboxNames = {"451", "474", "497"};
    String[] landmarkNames = {"454", "477", "500"};

    int[] strides = {8, 16, 32};

    for (int level = 0; level < strides.length; level++) {

        int stride = strides[level];

        int featureHeight = DETECTOR_HEIGHT / stride;
        int featureWidth = DETECTOR_WIDTH / stride;

        float[][] scores = (float[][])
                result.get(scoreNames[level]).get().getValue();

        float[][] boxes = (float[][])
                result.get(bboxNames[level]).get().getValue();

        float[][] landmarks = (float[][])
                result.get(landmarkNames[level]).get().getValue();

        int candidateIndex = 0;

        for (int y = 0; y < featureHeight; y++) {

            for (int x = 0; x < featureWidth; x++) {

                for (int anchor = 0; anchor < NUM_ANCHORS; anchor++) {

                    float confidence = scores[candidateIndex][0];

                    if (confidence >= confidenceThreshold) {

                        float centerX = x * stride;
                        float centerY = y * stride;

                        float x1 = centerX - boxes[candidateIndex][0] * stride;
                        float y1 = centerY - boxes[candidateIndex][1] * stride;

                        float x2 = centerX + boxes[candidateIndex][2] * stride;
                        float y2 = centerY + boxes[candidateIndex][3] * stride;

                        float[][] faceLandmarks = new float[5][2];

                        for (int point = 0; point < 5; point++) {

                            faceLandmarks[point][0] =
                                    centerX + landmarks[candidateIndex][point * 2] * stride;

                            faceLandmarks[point][1] =
                                    centerY + landmarks[candidateIndex][point * 2 + 1] * stride;
                        }

                        detections.add(new FaceDetection(
                                x1, y1, x2, y2,
                                confidence,
                                faceLandmarks
                        ));
                    }

                    candidateIndex++;
                }
            }
        }
    }

    return detections;
}


public List<FaceDetection> applyNms(
        List<FaceDetection> detections,
        float iouThreshold
) {

    detections.sort(
            (a, b) -> Float.compare(
                    b.getConfidence(),
                    a.getConfidence()
            )
    );

    List<FaceDetection> selected = new ArrayList<>();

    boolean[] removed = new boolean[detections.size()];

    for (int i = 0; i < detections.size(); i++) {

        if (removed[i]) {
            continue;
        }

        FaceDetection current = detections.get(i);
        selected.add(current);

        for (int j = i + 1; j < detections.size(); j++) {

            if (removed[j]) {
                continue;
            }

            float iou = calculateIoU(
                    current,
                    detections.get(j)
            );

            if (iou > iouThreshold) {
                removed[j] = true;
            }
        }
    }

    return selected;
}

private float calculateIoU(
        FaceDetection a,
        FaceDetection b
) {

    float intersectionX1 = Math.max(a.getX1(), b.getX1());
    float intersectionY1 = Math.max(a.getY1(), b.getY1());

    float intersectionX2 = Math.min(a.getX2(), b.getX2());
    float intersectionY2 = Math.min(a.getY2(), b.getY2());

    float intersectionWidth = Math.max(
            0,
            intersectionX2 - intersectionX1
    );

    float intersectionHeight = Math.max(
            0,
            intersectionY2 - intersectionY1
    );

    float intersectionArea =
            intersectionWidth * intersectionHeight;

    float areaA =
            (a.getX2() - a.getX1()) *
            (a.getY2() - a.getY1());

    float areaB =
            (b.getX2() - b.getX1()) *
            (b.getY2() - b.getY1());

    float unionArea = areaA + areaB - intersectionArea;

    if (unionArea <= 0) {
        return 0;
    }

    return intersectionArea / unionArea;
}


public List<FaceDetection> mapDetectionsToOriginalImage(
        List<FaceDetection> detections,
        int originalWidth,
        int originalHeight
) {

    float scale = Math.min(
            (float) DETECTOR_WIDTH / originalWidth,
            (float) DETECTOR_HEIGHT / originalHeight
    );

    int resizedWidth = Math.round(originalWidth * scale);
    int resizedHeight = Math.round(originalHeight * scale);

    float scaleX = (float) resizedWidth / originalWidth;
    float scaleY = (float) resizedHeight / originalHeight;

    List<FaceDetection> mapped = new ArrayList<>();

    for (FaceDetection face : detections) {

        float x1 = clamp(face.getX1() / scaleX, 0, originalWidth - 1);
        float y1 = clamp(face.getY1() / scaleY, 0, originalHeight - 1);

        float x2 = clamp(face.getX2() / scaleX, 0, originalWidth - 1);
        float y2 = clamp(face.getY2() / scaleY, 0, originalHeight - 1);

        float[][] originalLandmarks = new float[5][2];

        for (int i = 0; i < 5; i++) {
            originalLandmarks[i][0] =
                    clamp(face.getLandmarks()[i][0] / scaleX,
                            0, originalWidth - 1);

            originalLandmarks[i][1] =
                    clamp(face.getLandmarks()[i][1] / scaleY,
                            0, originalHeight - 1);
        }

        mapped.add(new FaceDetection(
                x1, y1, x2, y2,
                face.getConfidence(),
                originalLandmarks
        ));
    }

    return mapped;
}

private float clamp(float value, float min, float max) {
    return Math.max(min, Math.min(value, max));
}


public List<FaceDetection> detectFaces(Mat originalImage)
        throws OrtException {

    validateInputImage(originalImage);

    Mat resizedImage = null;
    Mat rgbImage = null;

    try {
        resizedImage = resizeImage(originalImage);
        rgbImage = convertBgrToRgb(resizedImage);

        float[] normalizedImage = normalizeImage(rgbImage);

        try (OnnxTensor inputTensor =
                     createInputTensor(normalizedImage);
             OrtSession.Result result =
                     runDetection(inputTensor)) {

            List<FaceDetection> detections =
                    decodeDetections(result, 0.50f);

            List<FaceDetection> filteredDetections =
                    applyNms(detections, 0.40f);

            return mapDetectionsToOriginalImage(
                    filteredDetections,
                    originalImage.cols(),
                    originalImage.rows()
            );
        }

    } finally {
        if (rgbImage != null) {
            rgbImage.release();
        }

        if (resizedImage != null) {
            resizedImage.release();
        }
    }
}
}
