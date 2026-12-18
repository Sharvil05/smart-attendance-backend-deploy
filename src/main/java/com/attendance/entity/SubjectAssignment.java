
package com.attendance.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(
    name = "subject_assignments",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "subject_id",
                "teacher_id",
                "class_id",
                "division"
            }
        )
    }
)
public class SubjectAssignment {

    @Id
    @UuidGenerator
    private String id;

    @Column(name = "subject_id", nullable = false)
    private String subjectId;

    @Column(name = "teacher_id", nullable = false)
    private String teacherId;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "division", nullable = false, length = 20)
    private String division;

    public SubjectAssignment() {
    }

    public String getId() {
        return id;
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
}
