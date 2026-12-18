package com.attendance.service;



import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.core.MatOfDouble;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FaceImageService {

    @Value("${app.face.min-sharpness:15.0}")
    private double minSharpness = 15.0;

    @Value("${app.face.min-brightness:30.0}")
    private double minBrightness = 30.0;

    @Value("${app.face.max-brightness:240.0}")
    private double maxBrightness = 240.0;

    public Mat decodeImage(byte[] imageBytes) {

        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalArgumentException(
                    "Image data cannot be empty"
            );
        }

        MatOfByte imageBuffer = new MatOfByte(imageBytes);

        Mat image = Imgcodecs.imdecode(
                imageBuffer,
                Imgcodecs.IMREAD_COLOR
        );

        imageBuffer.release();

        if (image.empty()) {
            image.release();

            throw new IllegalArgumentException(
                    "Invalid or unsupported image"
            );
        }

        return image;
    }


public void validateImage(Mat image) {

    if (image == null || image.empty()) {
        throw new IllegalArgumentException(
                "Image is empty"
        );
    }

    int width = image.cols();
    int height = image.rows();

    if (width < 100 || height < 100) {
        throw new IllegalArgumentException(
                "Image resolution is too small"
        );
    }

    if (width > 4096 || height > 4096) {
        throw new IllegalArgumentException(
                "Image resolution is too large"
        );
    }

        if (image.channels() != 3) {
            throw new IllegalArgumentException(
                    "Image must have 3 color channels"
            );
        }
    }

    /**
     * Evaluates OpenCV image sharpness (Laplacian variance) and mean brightness.
     */
    public Map<String, Double> assessImageQuality(Mat image) {
        validateImage(image);
        Mat gray = new Mat();
        Mat laplacian = new Mat();
        MatOfDouble mean = new MatOfDouble();
        MatOfDouble stdDev = new MatOfDouble();
        MatOfDouble grayMean = new MatOfDouble();
        MatOfDouble grayStd = new MatOfDouble();

        try {
            Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);
            Core.meanStdDev(gray, grayMean, grayStd);
            double brightness = grayMean.get(0, 0)[0];

            Imgproc.Laplacian(gray, laplacian, CvType.CV_64F);
            Core.meanStdDev(laplacian, mean, stdDev);
            double std = stdDev.get(0, 0)[0];
            double sharpness = std * std;

            return Map.of(
                    "brightness", Math.round(brightness * 100.0) / 100.0,
                    "sharpness", Math.round(sharpness * 100.0) / 100.0
            );
        } finally {
            gray.release();
            laplacian.release();
            mean.release();
            stdDev.release();
            grayMean.release();
            grayStd.release();
        }
    }

    public Map<String, Double> validateFaceImageQuality(Mat image) {
        Map<String, Double> metrics = assessImageQuality(image);
        double brightness = metrics.get("brightness");
        double sharpness = metrics.get("sharpness");

        if (brightness < minBrightness) {
            throw new IllegalArgumentException(
                    "Camera image is too dark (brightness " + brightness + "). Please improve lighting and try again.");
        }
        if (brightness > maxBrightness) {
            throw new IllegalArgumentException(
                    "Camera image is overexposed/too bright. Please avoid direct glare and try again.");
        }
        if (sharpness < minSharpness) {
            throw new IllegalArgumentException(
                    "Face image is too blurry (sharpness " + sharpness + "). Please hold steady and ensure focus.");
        }
        return metrics;
    }


public String testImage(byte[] imageBytes) {

    Mat image = decodeImage(imageBytes);

    try {
        validateImage(image);

        return "Image decoded successfully! "
                + "Width: " + image.cols()
                + ", Height: " + image.rows();

    } finally {
        image.release();
    }
}


}
