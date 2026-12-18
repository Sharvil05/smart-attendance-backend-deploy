package com.attendance.dto;



public class FaceDetection {

    private float x1;
    private float y1;
    private float x2;
    private float y2;

    private float confidence;

    private float[][] landmarks;

    public FaceDetection(
            float x1,
            float y1,
            float x2,
            float y2,
            float confidence,
            float[][] landmarks
    ) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.confidence = confidence;
        this.landmarks = landmarks;
    }

    public float getX1() {
        return x1;
    }

    public float getY1() {
        return y1;
    }

    public float getX2() {
        return x2;
    }

    public float getY2() {
        return y2;
    }

    public float getConfidence() {
        return confidence;
    }

    public float[][] getLandmarks() {
        return landmarks;
    }
}
