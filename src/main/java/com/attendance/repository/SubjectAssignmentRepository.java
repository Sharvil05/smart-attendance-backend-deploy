
package com.attendance.repository;

import com.attendance.entity.SubjectAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectAssignmentRepository
        extends JpaRepository<SubjectAssignment, String> {

    List<SubjectAssignment> findByTeacherId(String teacherId);

    List<SubjectAssignment> findByClassIdAndDivision(
            String classId,
            String division
    );

    List<SubjectAssignment> findByTeacherIdAndClassIdAndDivision(
            String teacherId,
            String classId,
            String division
    );

    List<SubjectAssignment> findBySubjectId(String subjectId);

    List<SubjectAssignment> findByTeacherIdAndClassId(
            String teacherId,
            String classId
    );

    Optional<SubjectAssignment> findBySubjectIdAndTeacherIdAndClassIdAndDivision(
            String subjectId,
            String teacherId,
            String classId,
            String division
    );

    boolean existsBySubjectIdAndTeacherIdAndClassIdAndDivision(
            String subjectId,
            String teacherId,
            String classId,
            String division
    );

    boolean existsByClassId(String classId);

    boolean existsBySubjectId(String subjectId);

    boolean existsByTeacherId(String teacherId);
}
