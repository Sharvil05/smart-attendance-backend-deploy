
package com.attendance.service;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import org.opencv.core.Mat;
import org.springframework.stereotype.Service;

import java.nio.FloatBuffer;
import java.util.Map;
import org.opencv.imgproc.Imgproc;

@Service
public class FaceRecognitionService {

    private final FaceModelService faceModelService;

    private static final int INPUT_WIDTH = 112;
    private static final int INPUT_HEIGHT = 112;
    private static final int EMBEDDING_SIZE = 512;

    public FaceRecognitionService(
            FaceModelService faceModelService
    ) {
        this.faceModelService = faceModelService;
    }


public float[] preprocessAlignedFace(Mat alignedFace) {

    if (alignedFace == null || alignedFace.empty()) {
        throw new IllegalArgumentException("Aligned face is empty");
    }

    if (alignedFace.cols() != INPUT_WIDTH
            || alignedFace.rows() != INPUT_HEIGHT) {
        throw new IllegalArgumentException(
                "Face image must be 112x112"
        );
    }

    if (alignedFace.channels() != 3) {
        throw new IllegalArgumentException(
                "Face image must have 3 color channels"
        );
    }

    Mat rgbImage = new Mat();

    try {
        Imgproc.cvtColor(
                alignedFace,
                rgbImage,
                Imgproc.COLOR_BGR2RGB
        );

        byte[] pixels = new byte[
                INPUT_WIDTH * INPUT_HEIGHT * 3
        ];

        rgbImage.get(0, 0, pixels);

        float[] normalized = new float[
                3 * INPUT_WIDTH * INPUT_HEIGHT
        ];

        int imageSize = INPUT_WIDTH * INPUT_HEIGHT;

        for (int y = 0; y < INPUT_HEIGHT; y++) {

            for (int x = 0; x < INPUT_WIDTH; x++) {

                int pixelIndex =
                        (y * INPUT_WIDTH + x) * 3;

                int outputIndex =
                        y * INPUT_WIDTH + x;

                for (int channel = 0; channel < 3; channel++) {

                    float pixel =
                            pixels[pixelIndex + channel] & 0xFF;

                    normalized[
                            channel * imageSize + outputIndex
                    ] = (pixel - 127.5f) / 127.5f;
                }
            }
        }

        return normalized;

    } finally {
        rgbImage.release();
    }
}

public OnnxTensor createRecognitionTensor(
        float[] normalizedFace
) throws OrtException {

    int expectedSize =
            3 * INPUT_WIDTH * INPUT_HEIGHT;

    if (normalizedFace == null
            || normalizedFace.length != expectedSize) {

        throw new IllegalArgumentException(
                "Invalid face tensor data"
        );
    }

    long[] shape = {
            1,
            3,
            INPUT_HEIGHT,
            INPUT_WIDTH
    };

    FloatBuffer buffer = FloatBuffer.wrap(normalizedFace);

    OrtEnvironment environment =
            OrtEnvironment.getEnvironment();

    return OnnxTensor.createTensor(
            environment,
            buffer,
            shape
    );
}


public float[] generateEmbedding(
        OnnxTensor inputTensor
) throws OrtException {

    OrtSession recognitionSession =
            faceModelService.getRecognitionSession();

    try (OrtSession.Result result =
                 recognitionSession.run(
                         Map.of("input.1", inputTensor)
                 )) {

        float[][] output = (float[][])
                result.get("683").get().getValue();

        if (output.length != 1
                || output[0].length != EMBEDDING_SIZE) {

            throw new IllegalStateException(
                    "Unexpected ArcFace embedding dimensions"
            );
        }

        return output[0].clone();
    }
}


public float[] normalizeEmbedding(float[] embedding) {

    if (embedding == null
            || embedding.length != EMBEDDING_SIZE) {

        throw new IllegalArgumentException(
                "Invalid face embedding"
        );
    }

    double sum = 0.0;

    for (float value : embedding) {

        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException(
                    "Embedding contains invalid values"
            );
        }

        sum += value * value;
    }

    double norm = Math.sqrt(sum);

    if (norm < 1e-12) {
        throw new IllegalArgumentException(
                "Face embedding has zero magnitude"
        );
    }

    float[] normalized = new float[EMBEDDING_SIZE];

    for (int i = 0; i < EMBEDDING_SIZE; i++) {
        normalized[i] = (float) (embedding[i] / norm);
    }

    return normalized;
}


}
