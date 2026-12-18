
package com.attendance.service;

import com.attendance.entity.SubjectAssignment;
import com.attendance.repository.SubjectAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubjectAssignmentService {

    private final SubjectAssignmentRepository repository;

    public SubjectAssignmentService(SubjectAssignmentRepository repository) {
        this.repository = repository;
    }

    private String normalizeDivision(String division) {
        return division == null ? null : division.trim().toUpperCase();
    }

    public SubjectAssignment save(SubjectAssignment assignment) {
        if (assignment.getSubjectId() == null || assignment.getSubjectId().isBlank()
                || assignment.getTeacherId() == null || assignment.getTeacherId().isBlank()
                || assignment.getClassId() == null || assignment.getClassId().isBlank()) {
            throw new IllegalArgumentException("Subject, teacher, and class are required");
        }
        String normalizedDivision = normalizeDivision(assignment.getDivision());
        if (normalizedDivision == null || !normalizedDivision.matches("[A-Z0-9_-]{1,20}")) {
            throw new IllegalArgumentException("Invalid division. Use 1-20 letters, numbers, hyphens or underscores.");
        }
        assignment.setSubjectId(assignment.getSubjectId().trim());
        assignment.setTeacherId(assignment.getTeacherId().trim());
        assignment.setClassId(assignment.getClassId().trim());
        assignment.setDivision(normalizedDivision);
        return repository.save(assignment);
    }

    public List<SubjectAssignment> findByTeacherId(String teacherId) {
        return repository.findByTeacherId(teacherId);
    }

    public List<SubjectAssignment> findByClassIdAndDivision(String classId, String division) {
        return repository.findByClassIdAndDivision(classId, normalizeDivision(division));
    }

    public List<SubjectAssignment> findByTeacherIdAndClassIdAndDivision(
            String teacherId, String classId, String division) {
        return repository.findByTeacherIdAndClassIdAndDivision(
                teacherId, classId, normalizeDivision(division));
    }

    public List<SubjectAssignment> findBySubjectId(String subjectId) {
        return repository.findBySubjectId(subjectId);
    }

    public List<SubjectAssignment> findByTeacherIdAndClassId(String teacherId, String classId) {
        return repository.findByTeacherIdAndClassId(teacherId, classId);
    }

    public Optional<SubjectAssignment> findAssignment(
            String subjectId,
            String teacherId,
            String classId,
            String division) {
        return repository.findBySubjectIdAndTeacherIdAndClassIdAndDivision(
                subjectId, teacherId, classId, normalizeDivision(division));
    }

    public boolean existsAssignment(
            String subjectId,
            String teacherId,
            String classId,
            String division) {
        if (subjectId == null || teacherId == null || classId == null || division == null) {
            return false;
        }
        return repository.existsBySubjectIdAndTeacherIdAndClassIdAndDivision(
                subjectId, teacherId, classId, normalizeDivision(division));
    }

    public Optional<SubjectAssignment> findById(String id) {
        return repository.findById(id);
    }

    public List<SubjectAssignment> findAll() {
        return repository.findAll();
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
}
