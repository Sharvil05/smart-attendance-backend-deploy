// 
package com.attendance.service;

import com.attendance.entity.User;
import org.opencv.core.Mat;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

@Service
public class StudentFaceRegistrationService {

    private final UserService userService;
    private final FaceImageService faceImageService;
    private final FaceRegistrationService faceRegistrationService;
    private final FaceStorageService faceStorageService;

    public StudentFaceRegistrationService(
            UserService userService,
            FaceImageService faceImageService,
            FaceRegistrationService faceRegistrationService,
            FaceStorageService faceStorageService
    ) {
        this.userService = userService;
        this.faceImageService = faceImageService;
        this.faceRegistrationService = faceRegistrationService;
        this.faceStorageService = faceStorageService;
    }

    @Transactional(rollbackFor = Exception.class)
    public User registerStudentWithFace(
            String username,
            String password,
            String email,
            String fullName,
            String parentEmail,
            String zprn,
            String department,
            String admissionAcademicYear,
            String requestedStudyYear,
            String requestedDivision,
            MultipartFile profileImage,
            MultipartFile image
    ) throws Exception {

        // Validate basic details
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (zprn == null || zprn.isBlank()) {
            throw new IllegalArgumentException("ZPRN is required");
        }

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department is required");
        }

        if (admissionAcademicYear == null || admissionAcademicYear.isBlank()) {
            throw new IllegalArgumentException("Admission academic year is required");
        }

        if (requestedStudyYear == null || requestedStudyYear.isBlank()) {
            throw new IllegalArgumentException("Requested study year is required");
        }

        // Normalize ZPRN
        zprn = zprn.trim().toUpperCase();

        // Check duplicate username
        if (userService.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check duplicate email
        if (userService.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Check duplicate ZPRN
        if (userService.existsByZprn(zprn)) {
            throw new IllegalArgumentException("This ZPRN is already registered");
        }

        // Validate images
        if (profileImage == null || profileImage.isEmpty()) {
            throw new IllegalArgumentException("Profile image is required");
        }

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Face image is required");
        }

        if (profileImage.getSize() > 5 * 1024 * 1024 ||
                image.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Each image must not exceed 5 MB");
        }

        Mat faceMat = faceImageService.decodeImage(image.getBytes());
        Mat profileMat = faceImageService.decodeImage(profileImage.getBytes());

        String imagePath = null;

        try {
            faceImageService.validateImage(faceMat);
            faceImageService.validateFaceImageQuality(faceMat);
            faceImageService.validateImage(profileMat);

            // Generate encrypted embedding from webcam face image
            String encryptedEmbedding =
                    faceRegistrationService.generateEncryptedFaceEmbedding(faceMat);

            User user = new User();

            user.setUsername(username);
            user.setPassword(password);
            user.setEmail(email);
            user.setFullName(fullName);

            user.setParentEmail(
                    parentEmail != null && !parentEmail.isBlank()
                            ? parentEmail.trim()
                            : null
            );

            // Student academic identification details
            user.setZprn(zprn);
            user.setDepartment(department.trim());
            user.setAdmissionAcademicYear(admissionAcademicYear.trim());
            user.setRequestedStudyYear(requestedStudyYear.trim());
            user.setRequestedDivision(
                    requestedDivision != null && !requestedDivision.isBlank()
                            ? requestedDivision.trim()
                            : null
            );

            // Student remains pending until Admin verification
            user.setRoleId(2);
            user.setIsApproved(false);

            user = userService.saveUser(user);

            // Save profile photo, not webcam image
            imagePath = faceStorageService.saveFaceImage(
                    profileImage,
                    user.getId()
            );

            user.setProfileImagePath(imagePath);
            user.setFaceEmbeddingEncrypted(encryptedEmbedding);

            return userService.updateUser(user);

        } catch (Exception e) {

            if (imagePath != null) {
                try {
                    faceStorageService.deleteFaceImage(imagePath);
                } catch (IOException cleanupException) {
                    e.addSuppressed(cleanupException);
                }
            }

            throw e;

        } finally {
            faceMat.release();
            profileMat.release();
        }
    }
}
