
package com.attendance.service;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class FaceModelService {

    private OrtEnvironment environment;

    private OrtSession detectionSession;
    private OrtSession recognitionSession;
    private OrtSession livenessSession;

    @PostConstruct
    public void loadModels() throws Exception {

        environment = OrtEnvironment.getEnvironment();

        Path detectionModel = extractModel("det_10g.onnx");
        Path recognitionModel = extractModel("w600k_r50.onnx");
        Path livenessModel = extractModel("minifasnet_v2.onnx");

        detectionSession = environment.createSession(
                detectionModel.toString(),
                new OrtSession.SessionOptions()
        );

        recognitionSession = environment.createSession(
                recognitionModel.toString(),
                new OrtSession.SessionOptions()
        );

        livenessSession = environment.createSession(
                livenessModel.toString(),
                new OrtSession.SessionOptions()
        );

        System.out.println("All three face models loaded successfully!");

        printModelDetails();
    }

    private Path extractModel(String fileName) throws IOException {

        Path modelPath = Files.createTempFile(
                "face-model-",
                ".onnx"
        );

        try (var input = getClass()
                .getClassLoader()
                .getResourceAsStream("models/" + fileName)) {

            if (input == null) {
                throw new IOException(
                        "Model not found: " + fileName
                );
            }

            Files.copy(
                    input,
                    modelPath,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        modelPath.toFile().deleteOnExit();

        return modelPath;
    }

    public void printModelDetails() {

        try {
            printSessionDetails("DETECTION", detectionSession);
            printSessionDetails("RECOGNITION", recognitionSession);
            printSessionDetails("LIVENESS", livenessSession);

        } catch (OrtException e) {
            throw new IllegalStateException(
                    "Unable to inspect face model details",
                    e
            );
        }
    }

    private void printSessionDetails(
            String modelName,
            OrtSession session
    ) throws OrtException {

        System.out.println("\n===== " + modelName + " MODEL =====");

        System.out.println("INPUT DETAILS:");

        for (var entry : session.getInputInfo().entrySet()) {
            System.out.println(
                    entry.getKey() + " : " + entry.getValue()
            );
        }

        System.out.println("OUTPUT DETAILS:");

        for (var entry : session.getOutputInfo().entrySet()) {
            System.out.println(
                    entry.getKey() + " : " + entry.getValue()
            );
        }
    }

    public OrtEnvironment getEnvironment() {
        return environment;
    }

    public OrtSession getDetectionSession() {
        return detectionSession;
    }

    public OrtSession getRecognitionSession() {
        return recognitionSession;
    }

    public OrtSession getLivenessSession() {
        return livenessSession;
    }

    @PreDestroy
    public void closeModels() throws Exception {

        if (detectionSession != null) {
            detectionSession.close();
        }

        if (recognitionSession != null) {
            recognitionSession.close();
        }

        if (livenessSession != null) {
            livenessSession.close();
        }
    }
}
