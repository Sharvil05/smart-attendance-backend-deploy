//package com.attendance.entity;
//
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Size;
//
//public class Subject {
//
//    private String id;
//
//    @NotBlank(message = "Subject name is required")
//    @Size(min = 2, max = 100, message = "Subject name must be between 2 and 100 characters")
//    private String subjectName;
//
//    @NotBlank(message = "Subject code is required")
//    @Size(min = 3, max = 10, message = "Subject code must be between 3 and 10 characters")
//    private String subjectCode;
//
//    private String description;
//
//    private String teacherId; // Store teacher ID instead of User object
//
//    private String classId; // Store class ID
//
//    private String createdAt;
//
//    // Constructors
//    public Subject() {
//        this.createdAt = java.time.LocalDateTime.now().toString();
//    }
//
//    public Subject(String subjectName, String subjectCode, String description, String teacherId) {
//        this();
//        this.subjectName = subjectName;
//        this.subjectCode = subjectCode;
//        this.description = description;
//        this.teacherId = teacherId;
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
//    public String getSubjectName() {
//        return subjectName;
//    }
//
//    public void setSubjectName(String subjectName) {
//        this.subjectName = subjectName;
//    }
//
//    public String getSubjectCode() {
//        return subjectCode;
//    }
//
//    public void setSubjectCode(String subjectCode) {
//        this.subjectCode = subjectCode;
//    }
//
//    public String getDescription() {
//        return description;
//    }
//
//    public void setDescription(String description) {
//        this.description = description;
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
//    public String getClassId() {
//        return classId;
//    }
//
//    public void setClassId(String classId) {
//        this.classId = classId;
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
//


package com.attendance.entity;

import jakarta.persistence.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @Column(length=36)
    private String id;

    @NotBlank(message = "Subject name is required")
    @Size(min = 2, max = 100, message = "Subject name must be between 2 and 100 characters")
    private String subjectName;

    @NotBlank(message = "Subject code is required")
    @Size(min = 3, max = 30, message = "Subject code must be between 3 and 30 characters")
    @Column(unique = true, length = 30)
    private String subjectCode;

    private String description;

    private String teacherId; // Store teacher ID instead of User object

    private String classId; // Store class ID

    private String createdAt;

    private Boolean defaultSubject = false;

    @PrePersist
    public void ensureId() { if (id == null || id.isBlank()) id = java.util.UUID.randomUUID().toString(); }

    // Constructors
    public Subject() {
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public Subject(String subjectName, String subjectCode, String description, String teacherId) {
        this();
        this.subjectName = subjectName;
        this.subjectCode = subjectCode;
        this.description = description;
        this.teacherId = teacherId;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    public Boolean getDefaultSubject() { return defaultSubject; }
    public void setDefaultSubject(Boolean value) { this.defaultSubject = value; }
}

