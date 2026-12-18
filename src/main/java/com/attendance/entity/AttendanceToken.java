////package com.attendance.entity;
////
////public class AttendanceToken {
////
////    private String id;
////
////    private String token;
////
////    private String subjectId; // Store subject ID instead of Subject object
////
////    private String teacherId; // Store teacher ID instead of User object
////
////    private String expiresAt;
////
////    private String createdAt;
////
////    private Boolean isActive = true;
////
////    private Double teacherLatitude;
////
////    private Double teacherLongitude;
////
////    public AttendanceToken() {
////        this.createdAt = java.time.LocalDateTime.now().toString();
////    }
////
////    public AttendanceToken(String token, String subjectId, String teacherId, String expiresAt) {
////        this();
////        this.token = token;
////        this.subjectId = subjectId;
////        this.teacherId = teacherId;
////        this.expiresAt = expiresAt;
////        this.isActive = true;
////    }
////
////    public String getId() {
////        return id;
////    }
////
////    public void setId(String id) {
////        this.id = id;
////    }
////
////    public String getToken() {
////        return token;
////    }
////
////    public void setToken(String token) {
////        this.token = token;
////    }
////
////    public String getSubjectId() {
////        return subjectId;
////    }
////
////    public void setSubjectId(String subjectId) {
////        this.subjectId = subjectId;
////    }
////
////    public String getTeacherId() {
////        return teacherId;
////    }
////
////    public void setTeacherId(String teacherId) {
////        this.teacherId = teacherId;
////    }
////
////    public String getExpiresAt() {
////        return expiresAt;
////    }
////
////    public void setExpiresAt(String expiresAt) {
////        this.expiresAt = expiresAt;
////    }
////
////    public String getCreatedAt() {
////        return createdAt;
////    }
////
////    public void setCreatedAt(String createdAt) {
////        this.createdAt = createdAt;
////    }
////
////    public Boolean getIsActive() {
////        return isActive;
////    }
////
////    public void setIsActive(Boolean active) {
////        isActive = active;
////    }
////
////    public Double getTeacherLatitude() {
////        return teacherLatitude;
////    }
////
////    public void setTeacherLatitude(Double teacherLatitude) {
////        this.teacherLatitude = teacherLatitude;
////    }
////
////    public Double getTeacherLongitude() {
////        return teacherLongitude;
////    }
////
////    public void setTeacherLongitude(Double teacherLongitude) {
////        this.teacherLongitude = teacherLongitude;
////    }
////
////    public boolean isExpired() {
////        if (expiresAt == null) return false;
////        try {
////            java.time.LocalDateTime expiry = java.time.LocalDateTime.parse(expiresAt);
////            return expiry.isBefore(java.time.LocalDateTime.now());
////        } catch (Exception e) {
////            return false;
////        }
////    }
////}
////
//
//
//package com.attendance.entity;
//
//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//import com.google.firebase.database.IgnoreExtraProperties;
//
//@JsonIgnoreProperties(ignoreUnknown = true)
//@IgnoreExtraProperties
//public class AttendanceToken {
//
//    private String id;
//
//    private String token;
//
//    private String subjectId; // Store subject ID instead of Subject object
//
//    private String teacherId; // Store teacher ID instead of User object
//
//    private String expiresAt;
//
//    private String createdAt;
//
//    private Boolean isActive = true;
//
//    private Double teacherLatitude;
//
//    private Double teacherLongitude;
//
//    // =========================
//    // Constructors
//    // =========================
//
//    public AttendanceToken() {
//        this.createdAt = java.time.LocalDateTime.now().toString();
//    }
//
//    public AttendanceToken(String token,
//                           String subjectId,
//                           String teacherId,
//                           String expiresAt) {
//
//        this();
//
//        this.token = token;
//        this.subjectId = subjectId;
//        this.teacherId = teacherId;
//        this.expiresAt = expiresAt;
//        this.isActive = true;
//    }
//
//    // =========================
//    // Getters and Setters
//    // =========================
//
//    public String getId() {
//        return id;
//    }
//
//    public void setId(String id) {
//        this.id = id;
//    }
//
//    public String getToken() {
//        return token;
//    }
//
//    public void setToken(String token) {
//        this.token = token;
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
//    public String getTeacherId() {
//        return teacherId;
//    }
//
//    public void setTeacherId(String teacherId) {
//        this.teacherId = teacherId;
//    }
//
//    public String getExpiresAt() {
//        return expiresAt;
//    }
//
//    public void setExpiresAt(String expiresAt) {
//        this.expiresAt = expiresAt;
//    }
//
//    public String getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(String createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    public Boolean getIsActive() {
//        return isActive;
//    }
//
//    public void setIsActive(Boolean active) {
//        isActive = active;
//    }
//
//    public Double getTeacherLatitude() {
//        return teacherLatitude;
//    }
//
//    public void setTeacherLatitude(Double teacherLatitude) {
//        this.teacherLatitude = teacherLatitude;
//    }
//
//    public Double getTeacherLongitude() {
//        return teacherLongitude;
//    }
//
//    public void setTeacherLongitude(Double teacherLongitude) {
//        this.teacherLongitude = teacherLongitude;
//    }
//
//    // =========================
//    // Helper Method
//    // =========================
//
//    public boolean isExpired() {
//
//        if (expiresAt == null || expiresAt.isBlank()) {
//            return false;
//        }
//
//        try {
//            java.time.LocalDateTime expiry =
//                    java.time.LocalDateTime.parse(expiresAt);
//
//            return expiry.isBefore(java.time.LocalDateTime.now());
//
//        } catch (Exception e) {
//            return false;
//        }
//    }
//}

package com.attendance.entity;

import jakarta.persistence.*;


@Entity
@Table(
    name = "attendance_tokens",
    indexes = {
        @Index(name = "idx_token_subject_active", columnList = "subjectId, isActive"),
        @Index(name = "idx_token_sub_cls_div_act", columnList = "subjectId, classId, division, isActive")
    }
)
public class AttendanceToken {

    @Id
    @Column(length=36)
    private String id;

    @Column(unique=true, length=100)
    private String token;

    private String subjectId; // Store subject ID instead of Subject object

    private String teacherId; // Store teacher ID instead of User object

    private String expiresAt;

    private String createdAt;

    private Boolean isActive = true;

    private Double teacherLatitude;

    private Double teacherLongitude;
    private String classId;

    private String division;

    @Column(nullable = false)
    private Integer allowedRadius = 100;

    @PrePersist
    public void ensureId() { if (id == null || id.isBlank()) id = java.util.UUID.randomUUID().toString(); }

    // =========================
    // Constructors
    // =========================

    public AttendanceToken() {
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public AttendanceToken(String token,
                           String subjectId,
                           String teacherId,
                           String expiresAt) {

        this();

        this.token = token;
        this.subjectId = subjectId;
        this.teacherId = teacherId;
        this.expiresAt = expiresAt;
        this.isActive = true;
    }

    // =========================
    // Getters and Setters
    // =========================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public Double getTeacherLatitude() {
        return teacherLatitude;
    }

    public void setTeacherLatitude(Double teacherLatitude) {
        this.teacherLatitude = teacherLatitude;
    }

    public Double getTeacherLongitude() {
        return teacherLongitude;
    }

    public void setTeacherLongitude(Double teacherLongitude) {
        this.teacherLongitude = teacherLongitude;
    }

    public Integer getAllowedRadius() {
    return allowedRadius;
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

public void setAllowedRadius(Integer allowedRadius) {
    this.allowedRadius = allowedRadius;
}

    // =========================
    // Helper Method
    // =========================

    public boolean isExpired() {
        if (expiresAt == null || expiresAt.isBlank()) {
            return true;
        }

        try {
            java.time.LocalDateTime expiry = java.time.LocalDateTime.parse(expiresAt.trim());
            java.time.LocalDateTime nowIst = java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Kolkata"));
            return !expiry.isAfter(nowIst);
        } catch (Exception e) {
            return true;
        }
    }
}