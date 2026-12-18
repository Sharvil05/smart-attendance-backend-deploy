package com.attendance.service;

import com.attendance.entity.Subject;
import com.attendance.entity.User;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.AttendanceTokenRepository;
import com.attendance.repository.SubjectAssignmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubjectService {

    @Autowired
    private JpaSubjectRepositoryService subjectRepositoryService;

    @Autowired
    private SubjectAssignmentRepository subjectAssignmentRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private AttendanceTokenRepository attendanceTokenRepository;

    public Subject saveSubject(Subject subject) {
        if (subject.getSubjectName() != null) {
            subject.setSubjectName(subject.getSubjectName().trim());
        }
        if (subject.getSubjectCode() != null) {
            subject.setSubjectCode(subject.getSubjectCode().trim().toUpperCase());
        }
        return subjectRepositoryService.save(subject);
    }

    public List<Subject> findAllSubjects() {
        return subjectRepositoryService.findAll();
    }

    public List<Subject> findByTeacher(User teacher) {
        return subjectRepositoryService.findByTeacher(teacher);
    }

    public Optional<Subject> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return subjectRepositoryService.findById(id.trim());
    }

    public Optional<Subject> findBySubjectCode(String subjectCode) {
        if (subjectCode == null || subjectCode.isBlank()) {
            return Optional.empty();
        }
        return subjectRepositoryService.findBySubjectCode(subjectCode.trim());
    }

    public Long countAllSubjects() {
        return subjectRepositoryService.countAllSubjects();
    }

    public Long countByTeacher(User teacher) {
        return subjectRepositoryService.countByTeacher(teacher);
    }

    public boolean existsBySubjectCode(String subjectCode) {
        if (subjectCode == null || subjectCode.isBlank()) {
            return false;
        }
        return subjectRepositoryService.existsBySubjectCode(subjectCode.trim());
    }

    public Subject createSubject(String subjectName, String subjectCode, String description, User teacher) {
        Subject subject = new Subject();
        subject.setSubjectName(subjectName);
        subject.setSubjectCode(subjectCode);
        subject.setDescription(description);
        subject.setTeacherId(teacher != null ? teacher.getId() : null);
        return saveSubject(subject);
    }

    public void deleteSubject(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Subject ID is required");
        }
        String trimmedId = id.trim();
        if (findById(trimmedId).isEmpty()) {
            throw new IllegalArgumentException("Subject not found");
        }
        if (subjectAssignmentRepository.existsBySubjectId(trimmedId)
                || attendanceRepository.existsBySubjectId(trimmedId)
                || attendanceTokenRepository.existsBySubjectId(trimmedId)) {
            throw new IllegalStateException(
                    "Cannot delete subject because it has active teacher assignments, attendance records, or QR sessions."
            );
        }
        subjectRepositoryService.delete(trimmedId);
    }

    public Subject saveDefaultSubject(Subject subject) {
        return subjectRepositoryService.saveDefaultSubject(subject);
    }

    public List<Subject> findAllDefaultSubjects() {
        return subjectRepositoryService.findAllDefaultSubjects();
    }

    public boolean existsDefaultSubjectByCode(String subjectCode) {
        return subjectRepositoryService.existsDefaultSubjectByCode(subjectCode);
    }
}
