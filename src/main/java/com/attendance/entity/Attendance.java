//package com.attendance.entity;
//
//import jakarta.validation.constraints.NotNull;
//
//public class Attendance {
//
//    private String id;
//
//    private String studentId; // Store student ID instead of User object
//
//    private String subjectId; // Store subject ID instead of Subject object
//
//    @NotNull(message = "Attendance date is required")
//    private String attendanceDate;
//
//    private Double latitude;
//
//    private Double longitude;
//
//    private String locationAddress;
//
//    private String status = "PRESENT"; // PRESENT, ABSENT, LATE
//
//    private String remarks;
//
//    private String createdAt;
//
//    // Constructors
//    public Attendance() {
//        this.createdAt = java.time.LocalDateTime.now().toString();
//    }
//
//    public Attendance(String studentId, String subjectId, String attendanceDate,
//                     Double latitude, Double longitude, String locationAddress) {
//        this();
//        this.studentId = studentId;
//        this.subjectId = subjectId;
//        this.attendanceDate = attendanceDate;
//        this.latitude = latitude;
//        this.longitude = longitude;
//        this.locationAddress = locationAddress;
//    }
//
//    // Getters and Setters
//    public String getId() {
//        return id;
//    }
//
//    public void setId(String id) {
//        this.id = id;
//    }
//
//    public String getStudentId() {
//        return studentId;
//    }
//
//    public void setStudentId(String studentId) {
//        this.studentId = studentId;
//    }
//
//    public String getSubjectId() {
//        return subjectId;
//    }
//
//    public void setSubjectId(String subjectId) {
//        this.subjectId = subjectId;
//    }
//
//    public String getAttendanceDate() {
//        return attendanceDate;
//    }
//
//    public void setAttendanceDate(String attendanceDate) {
//        this.attendanceDate = attendanceDate;
//    }
//
//    public Double getLatitude() {
//        return latitude;
//    }
//
//    public void setLatitude(Double latitude) {
//        this.latitude = latitude;
//    }
//
//    public Double getLongitude() {
//        return longitude;
//    }
//
//    public void setLongitude(Double longitude) {
//        this.longitude = longitude;
//    }
//
//    public String getLocationAddress() {
//        return locationAddress;
//    }
//
//    public void setLocationAddress(String locationAddress) {
//        this.locationAddress = locationAddress;
//    }
//
//    public String getStatus() {
//        return status;
//    }
//
//    public void setStatus(String status) {
//        this.status = status;
//    }
//
//    public String getRemarks() {
//        return remarks;
//    }
//
//    public void setRemarks(String remarks) {
//        this.remarks = remarks;
//    }
//
//    public String getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(String createdAt) {
//        this.createdAt = createdAt;
//    }
//}

package com.attendance.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(
    name = "attendance_records",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_attendance_student_subject_day",
            columnNames = {"student_id", "subject_id", "attendance_day"}
        )
    },
    indexes = {
        @Index(name = "idx_att_student_day", columnList = "student_id, attendance_day"),
        @Index(name = "idx_att_subject", columnList = "subject_id"),
        @Index(name = "idx_att_class_div", columnList = "class_id, division")
    }
)
public class Attendance {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "student_id", length = 36)
    private String studentId; // Store student ID instead of User object

    @Column(name = "subject_id", length = 36)
    private String subjectId; // Store subject ID instead of Subject object

    @Column(name = "class_id", length = 36)
    private String classId;

    @Column(name = "division", length = 20)
    private String division;

    @Column(name = "token_id", length = 36)
    private String tokenId;

    @NotNull(message = "Attendance date is required")
    @Column(nullable = false, length = 40)
    private String attendanceDate;

    @Column(name = "attendance_day")
    private LocalDate attendanceDay;

    private Double latitude;

    private Double longitude;

    private String locationAddress;

    private String status = "PRESENT"; // PRESENT, ABSENT, LATE

    private String remarks;

    private String createdAt;

    @Column(name = "face_similarity")
    private Double faceSimilarity;

    @Column(name = "liveness_score")
    private Double livenessScore;

    @Column(name = "distance_meters")
    private Double distanceMeters;

    @Column(name = "liveness_mode", length = 30)
    private String livenessMode;

    @Column(name = "anomaly_flag")
    private Boolean anomalyFlag = false;

    @Column(name = "anomaly_reason", length = 500)
    private String anomalyReason;

    @PrePersist
    public void ensureDefaults() {
        if (id == null || id.isBlank()) {
            id = java.util.UUID.randomUUID().toString();
        }
        if (attendanceDay == null) {
            if (attendanceDate != null && !attendanceDate.isBlank()) {
                try {
                    attendanceDay = LocalDateTime.parse(attendanceDate.trim()).toLocalDate();
                } catch (Exception e) {
                    try {
                        attendanceDay = LocalDate.parse(attendanceDate.trim().substring(0, 10));
                    } catch (Exception ignored) {
                        attendanceDay = LocalDate.now(IST);
                    }
                }
            } else {
                attendanceDay = LocalDate.now(IST);
            }
        }
    }

    // Constructors
    public Attendance() {
        this.createdAt = LocalDateTime.now(IST).toString();
    }

    public Attendance(String studentId, String subjectId, String attendanceDate,
                      Double latitude, Double longitude, String locationAddress) {
        this();
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.attendanceDate = attendanceDate;
        this.latitude = latitude;
        this.longitude = longitude;
        this.locationAddress = locationAddress;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getDivision() {
        return division;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(String attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public LocalDate getAttendanceDay() {
        return attendanceDay;
    }

    public void setAttendanceDay(LocalDate attendanceDay) {
        this.attendanceDay = attendanceDay;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        this.locationAddress = locationAddress;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Double getFaceSimilarity() {
        return faceSimilarity;
    }

    public void setFaceSimilarity(Double faceSimilarity) {
        this.faceSimilarity = faceSimilarity;
    }

    public Double getLivenessScore() {
        return livenessScore;
    }

    public void setLivenessScore(Double livenessScore) {
        this.livenessScore = livenessScore;
    }

    public Double getDistanceMeters() {
        return distanceMeters;
    }

    public void setDistanceMeters(Double distanceMeters) {
        this.distanceMeters = distanceMeters;
    }

    public String getLivenessMode() {
        return livenessMode;
    }

    public void setLivenessMode(String livenessMode) {
        this.livenessMode = livenessMode;
    }

    public Boolean getAnomalyFlag() {
        return anomalyFlag;
    }

    public void setAnomalyFlag(Boolean anomalyFlag) {
        this.anomalyFlag = anomalyFlag;
    }

    public String getAnomalyReason() {
        return anomalyReason;
    }

    public void setAnomalyReason(String anomalyReason) {
        this.anomalyReason = anomalyReason;
    }
}

