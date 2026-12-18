
// package com.attendance.service;

// import ai.onnxruntime.OnnxTensor;
// import ai.onnxruntime.OrtSession;
// import ai.onnxruntime.TensorInfo;
// import com.attendance.dto.FaceDetection;
// import org.opencv.core.CvType;
// import org.opencv.core.Mat;
// import org.opencv.core.Rect;
// import org.opencv.core.Size;
// import org.opencv.imgproc.Imgproc;
// import org.springframework.stereotype.Service;

// import java.nio.FloatBuffer;
// import java.util.HashMap;
// import java.util.Map;
// import org.opencv.imgcodecs.Imgcodecs;

// @Service
// public class FaceLivenessService {

//     private static final int INPUT_SIZE = 80;
//     private static final float CROP_SCALE = 2.7f;

//     private final FaceModelService faceModelService;

//     public FaceLivenessService(FaceModelService faceModelService) {
//         this.faceModelService = faceModelService;
//     }

//     public float[] predictScores(Mat image, FaceDetection face) throws Exception {

//         if (image == null || image.empty()) {
//             throw new IllegalArgumentException("Image is empty.");
//         }

//         if (face == null) {
//             throw new IllegalArgumentException("Face detection is missing.");
//         }

//         Mat faceCrop = cropFace(image, face);
//         System.out.println("===== FACE CROP DEBUG =====");
// System.out.println("Original image: "
//         + image.cols() + " x " + image.rows());

// System.out.println("Face bounding box: "
//         + face.getX1() + ", "
//         + face.getY1() + ", "
//         + face.getX2() + ", "
//         + face.getY2());

// System.out.println("Crop dimensions: "
//         + faceCrop.cols() + " x " + faceCrop.rows());
//         Mat resized = new Mat();

//         try {
//             Imgproc.resize(
//                     faceCrop,
//                     resized,
//                     new Size(INPUT_SIZE, INPUT_SIZE)
//             );

//             Imgcodecs.imwrite(
//         "liveness-input-debug.png",
//         resized
// );

// System.out.println(
//         "Debug image saved: liveness-input-debug.png"
// );

//             float[] inputData = preprocess(resized);

//             OrtSession session = faceModelService.getLivenessSession();

//             long[] shape = {1, 3, INPUT_SIZE, INPUT_SIZE};

//             try (OnnxTensor tensor = OnnxTensor.createTensor(
//                     faceModelService.getEnvironment(),
//                     FloatBuffer.wrap(inputData),
//                     shape
//             )) {

//                 Map<String, OnnxTensor> inputs = new HashMap<>();
//                 inputs.put("input", tensor);

//                 try (OrtSession.Result result = session.run(inputs)) {

//                     float[][] output = (float[][]) result
//                             .get(0)
//                             .getValue();

//                     if (output == null || output.length == 0
//                             || output[0].length != 3) {
//                         throw new IllegalStateException(
//                                 "Unexpected liveness model output."
//                         );
//                     }

//                     System.out.println("===== LIVENESS DEBUG =====");
// System.out.println("Raw model output: "
//         + java.util.Arrays.toString(output[0]));

// System.out.println("Input tensor values:");
// System.out.println("First value: " + inputData[0]);
// System.out.println("Last value: "
//         + inputData[inputData.length - 1]);

// return softmax(output[0]);
//                 }
//             }

//         } finally {
//             faceCrop.release();
//             resized.release();
//         }
//     }

// private Mat cropFace(Mat image, FaceDetection face) {

//     float x1 = face.getX1();
//     float y1 = face.getY1();
//     float x2 = face.getX2();
//     float y2 = face.getY2();

//     float boxWidth = x2 - x1;
//     float boxHeight = y2 - y1;

//     if (boxWidth <= 0 || boxHeight <= 0) {
//         throw new IllegalArgumentException("Invalid face bounding box.");
//     }

//     float scale = Math.min(
//             CROP_SCALE,
//             Math.min(
//                     (image.rows() - 1.0f) / boxHeight,
//                     (image.cols() - 1.0f) / boxWidth
//             )
//     );

//     float centerX = x1 + boxWidth / 2.0f;
//     float centerY = y1 + boxHeight / 2.0f;

//     int left = Math.max(
//             0,
//             (int) (centerX - boxWidth * scale / 2.0f)
//     );

//     int top = Math.max(
//             0,
//             (int) (centerY - boxHeight * scale / 2.0f)
//     );

//     int right = Math.min(
//             image.cols() - 1,
//             (int) (centerX + boxWidth * scale / 2.0f)
//     );

//     int bottom = Math.min(
//             image.rows() - 1,
//             (int) (centerY + boxHeight * scale / 2.0f)
//     );

//     if (right <= left || bottom <= top) {
//         throw new IllegalArgumentException("Invalid face crop.");
//     }

//     Rect rectangle = new Rect(
//             left,
//             top,
//             right - left + 1,
//             bottom - top + 1
//     );

//     return new Mat(image, rectangle).clone();
// }

//     private float[] preprocess(Mat image) {

//         Mat floatImage = new Mat();
//         image.convertTo(floatImage, CvType.CV_32FC3, 1.0 / 255.0);

//         try {
//             int channelSize = INPUT_SIZE * INPUT_SIZE;
//             float[] data = new float[3 * channelSize];

//             for (int y = 0; y < INPUT_SIZE; y++) {
//                 for (int x = 0; x < INPUT_SIZE; x++) {

//                     double[] pixel = floatImage.get(y, x);

//                     int index = y * INPUT_SIZE + x;

//                     // Model expects BGR channel order.
//                     data[index] = (float) pixel[0];
//                     data[channelSize + index] = (float) pixel[1];
//                     data[2 * channelSize + index] = (float) pixel[2];
//                 }
//             }

//             return data;

//         } finally {
//             floatImage.release();
//         }
//     }

//     private float[] softmax(float[] logits) {

//         float max = Math.max(
//                 logits[0],
//                 Math.max(logits[1], logits[2])
//         );

//         double sum = 0.0;
//         float[] probabilities = new float[3];

//         for (int i = 0; i < 3; i++) {
//             probabilities[i] = (float) Math.exp(logits[i] - max);
//             sum += probabilities[i];
//         }

//         for (int i = 0; i < 3; i++) {
//             probabilities[i] /= (float) sum;
//         }

//         return probabilities;
//     }
// }



package com.attendance.service;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtSession;
import com.attendance.dto.FaceDetection;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Rect;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.springframework.stereotype.Service;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;

@Service
public class FaceLivenessService {

    private static final int INPUT_SIZE = 80;
    private static final float CROP_SCALE = 2.7f;

    // Silent-Face-Anti-Spoofing (2.7_80x80_MiniFASNetV2): 0 = print/bg spoof, 1 = live face, 2 = replay/screen spoof.
    public static final int PRINT_ATTACK_CLASS = 0;
    public static final int LIVE_CLASS = 1;
    public static final int REPLAY_ATTACK_CLASS = 2;

    private final FaceModelService faceModelService;

    public FaceLivenessService(FaceModelService faceModelService) {
        this.faceModelService = faceModelService;
    }

    public float[] predictScores(Mat image, FaceDetection face)
            throws Exception {

        if (image == null || image.empty()) {
            throw new IllegalArgumentException("Image is empty.");
        }

        if (face == null) {
            throw new IllegalArgumentException(
                    "Face detection is missing."
            );
        }

        Mat faceCrop = cropFace(image, face);
        Mat resized = new Mat();

        try {
            Imgproc.resize(
                    faceCrop,
                    resized,
                    new Size(INPUT_SIZE, INPUT_SIZE)
            );

            float[] inputData = preprocess(resized);

            OrtSession session =
                    faceModelService.getLivenessSession();

            long[] shape = {1, 3, INPUT_SIZE, INPUT_SIZE};

            try (OnnxTensor tensor = OnnxTensor.createTensor(
                    faceModelService.getEnvironment(),
                    FloatBuffer.wrap(inputData),
                    shape
            )) {

                Map<String, OnnxTensor> inputs = new HashMap<>();
                inputs.put("input", tensor);

                try (OrtSession.Result result = session.run(inputs)) {

                    float[][] output =
                            (float[][]) result.get(0).getValue();

                    if (output == null ||
                            output.length == 0 ||
                            output[0].length != 3) {

                        throw new IllegalStateException(
                                "Unexpected liveness model output."
                        );
                    }

                    for (float value : output[0]) {
                        if (!Float.isFinite(value)) {
                            throw new IllegalStateException(
                                    "Invalid liveness model output."
                            );
                        }
                    }

                    return softmax(output[0]);
                }
            }

        } finally {
            faceCrop.release();
            resized.release();
        }
    }

    private Mat cropFace(Mat image, FaceDetection face) {

        float x1 = face.getX1();
        float y1 = face.getY1();
        float x2 = face.getX2();
        float y2 = face.getY2();

        float boxWidth = x2 - x1;
        float boxHeight = y2 - y1;

        if (boxWidth <= 0 || boxHeight <= 0) {
            throw new IllegalArgumentException(
                    "Invalid face bounding box."
            );
        }

        float scale = Math.min(
                CROP_SCALE,
                Math.min(
                        (image.rows() - 1.0f) / boxHeight,
                        (image.cols() - 1.0f) / boxWidth
                )
        );

        float centerX = x1 + boxWidth / 2.0f;
        float centerY = y1 + boxHeight / 2.0f;

        int left = Math.max(
                0,
                (int) (centerX - boxWidth * scale / 2.0f)
        );

        int top = Math.max(
                0,
                (int) (centerY - boxHeight * scale / 2.0f)
        );

        int right = Math.min(
                image.cols() - 1,
                (int) (centerX + boxWidth * scale / 2.0f)
        );

        int bottom = Math.min(
                image.rows() - 1,
                (int) (centerY + boxHeight * scale / 2.0f)
        );

        if (right <= left || bottom <= top) {
            throw new IllegalArgumentException(
                    "Invalid face crop."
            );
        }

        Rect rectangle = new Rect(
                left,
                top,
                right - left + 1,
                bottom - top + 1
        );

        return new Mat(image, rectangle).clone();
    }

    private float[] preprocess(Mat image) {

        Mat floatImage = new Mat();

        image.convertTo(
                floatImage,
                CvType.CV_32FC3,
                1.0
        );

        try {
            int channelSize = INPUT_SIZE * INPUT_SIZE;

            float[] data = new float[3 * channelSize];

            for (int y = 0; y < INPUT_SIZE; y++) {
                for (int x = 0; x < INPUT_SIZE; x++) {

                    double[] pixel = floatImage.get(y, x);

                    int index = y * INPUT_SIZE + x;

                    // BGR channel order in [0, 255] matching MiniFASNetV2 training input.
                    data[index] = (float) pixel[0];
                    data[channelSize + index] =
                            (float) pixel[1];
                    data[2 * channelSize + index] =
                            (float) pixel[2];
                }
            }

            return data;

        } finally {
            floatImage.release();
        }
    }

    private float[] softmax(float[] logits) {

        float max = Math.max(
                logits[0],
                Math.max(logits[1], logits[2])
        );

        double sum = 0.0;
        float[] probabilities = new float[3];

        for (int i = 0; i < 3; i++) {
            probabilities[i] =
                    (float) Math.exp(logits[i] - max);

            sum += probabilities[i];
        }

        if (sum == 0.0 || !Double.isFinite(sum)) {
            throw new IllegalStateException(
                    "Unable to calculate liveness probabilities."
            );
        }

        for (int i = 0; i < 3; i++) {
            probabilities[i] /= (float) sum;
        }

        return probabilities;
    }
}
