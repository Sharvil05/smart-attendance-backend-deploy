package com.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(
    name = "student_class_history",
    indexes = {
        @Index(name = "idx_sch_student_id", columnList = "studentId"),
        @Index(name = "idx_sch_class_id", columnList = "classId"),
        @Index(name = "idx_sch_student_end", columnList = "studentId, endDate")
    }
)
public class StudentClassHistory {

    @Id
    @UuidGenerator
    private String id;

    @Column(nullable = false)
    private String studentId;

    @Column(nullable = false)
    private String classId;

    @Column(name = "assigned_division", length = 20)
private String assignedDivision;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    private String assignedBy;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(String assignedBy) {
        this.assignedBy = assignedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAssignedDivision() {
    return assignedDivision;
}

public void setAssignedDivision(String assignedDivision) {
    this.assignedDivision = assignedDivision;
}
    
}
