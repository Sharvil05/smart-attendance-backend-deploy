package com.attendance.config;


import ai.onnxruntime.OrtEnvironment;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OnnxConfig {

    @PostConstruct
    public void initializeOnnx() {

        OrtEnvironment environment = OrtEnvironment.getEnvironment();

        System.out.println(
                "ONNX Runtime loaded successfully: "
                        + environment.getVersion()
        );
    }
}
