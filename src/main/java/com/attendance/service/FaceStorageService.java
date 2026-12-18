
package com.attendance.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FaceStorageService {

    @Value("${app.face.storage-dir}")
    private String storageDirectory;

    public String saveFaceImage(MultipartFile file, String userId)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Face image is required");
        }

      if (userId == null || userId.isBlank()) {
    throw new IllegalArgumentException("User ID is required");
}

        String filename = userId + "_" + UUID.randomUUID() + ".jpg";

        Path directory = Paths.get(storageDirectory)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(directory);

        Path destination = directory.resolve(filename).normalize();

        if (!destination.startsWith(directory)) {
            throw new IllegalArgumentException("Invalid image path");
        }

        Files.write(destination, file.getBytes());

        return destination.toString();
    }

    public void deleteFaceImage(String imagePath) throws IOException {

        if (imagePath == null || imagePath.isBlank()) {
            return;
        }

        Path path = Paths.get(imagePath).toAbsolutePath().normalize();

        Path directory = Paths.get(storageDirectory)
                .toAbsolutePath()
                .normalize();

        if (!path.startsWith(directory)) {
            throw new IllegalArgumentException("Invalid image path");
        }

        Files.deleteIfExists(path);
    }
}
