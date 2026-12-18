
package com.attendance.service;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.springframework.stereotype.Service;

@Service
public class FaceAlignmentService {

    private static final int OUTPUT_SIZE = 112;

    // Standard ArcFace five-point landmark positions
    private static final double[][] ARCFACE_TEMPLATE = {
            {38.2946, 51.6963},  // Left eye
            {73.5318, 51.5014},  // Right eye
            {56.0252, 71.7366},  // Nose
            {41.5493, 92.3655},  // Left mouth
            {70.7299, 92.2041}   // Right mouth
    };

    public Mat alignFace(Mat image, float[][] landmarks) {

        if (image == null || image.empty()) {
            throw new IllegalArgumentException("Input image is empty");
        }

        if (landmarks == null || landmarks.length != 5) {
            throw new IllegalArgumentException(
                    "Exactly five facial landmarks are required"
            );
        }

        for (float[] point : landmarks) {
            if (point == null || point.length != 2
                    || !Float.isFinite(point[0])
                    || !Float.isFinite(point[1])) {
                throw new IllegalArgumentException(
                        "Invalid facial landmark coordinates"
                );
            }
        }

        double sourceMeanX = 0;
        double sourceMeanY = 0;
        double targetMeanX = 0;
        double targetMeanY = 0;

        for (int i = 0; i < 5; i++) {
            sourceMeanX += landmarks[i][0];
            sourceMeanY += landmarks[i][1];

            targetMeanX += ARCFACE_TEMPLATE[i][0];
            targetMeanY += ARCFACE_TEMPLATE[i][1];
        }

        sourceMeanX /= 5;
        sourceMeanY /= 5;
        targetMeanX /= 5;
        targetMeanY /= 5;

        double numeratorA = 0;
        double numeratorB = 0;
        double denominator = 0;

        for (int i = 0; i < 5; i++) {

            double x = landmarks[i][0] - sourceMeanX;
            double y = landmarks[i][1] - sourceMeanY;

            double u = ARCFACE_TEMPLATE[i][0] - targetMeanX;
            double v = ARCFACE_TEMPLATE[i][1] - targetMeanY;

            numeratorA += x * u + y * v;
            numeratorB += x * v - y * u;

            denominator += x * x + y * y;
        }

        if (denominator < 1e-8) {
            throw new IllegalArgumentException(
                    "Invalid facial landmark geometry"
            );
        }

        double a = numeratorA / denominator;
        double b = numeratorB / denominator;

        double tx = targetMeanX - a * sourceMeanX + b * sourceMeanY;
        double ty = targetMeanY - b * sourceMeanX - a * sourceMeanY;

        Mat transform = Mat.zeros(2, 3, CvType.CV_64F);

        try {
            transform.put(0, 0, new double[]{a, -b, tx});
            transform.put(1, 0, new double[]{b, a, ty});

            Mat alignedFace = new Mat();

            Imgproc.warpAffine(
                    image,
                    alignedFace,
                    transform,
                    new Size(OUTPUT_SIZE, OUTPUT_SIZE)
            );

            return alignedFace;

        } finally {
            transform.release();
        }
    }
}
