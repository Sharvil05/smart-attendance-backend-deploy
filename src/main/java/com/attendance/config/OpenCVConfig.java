package com.attendance.config;

import nu.pattern.OpenCV;
import org.opencv.core.Core;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class OpenCVConfig {

    @PostConstruct
    public void loadOpenCV() {

        OpenCV.loadLocally();

        System.out.println(
                "OpenCV loaded successfully: " + Core.VERSION
        );
    }
}