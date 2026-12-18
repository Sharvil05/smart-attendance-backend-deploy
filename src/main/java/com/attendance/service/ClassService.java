package com.attendance.service;

import com.attendance.entity.ClassEntity;
import com.attendance.repository.StudentClassHistoryRepository;
import com.attendance.repository.SubjectAssignmentRepository;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClassService {

    @Autowired
    private JpaClassRepositoryService classRepositoryService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentClassHistoryRepository studentClassHistoryRepository;

    @Autowired
    private SubjectAssignmentRepository subjectAssignmentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    public ClassEntity saveClass(ClassEntity classEntity) {
        if (classEntity.getClassName() != null) {
            classEntity.setClassName(classEntity.getClassName().trim());
        }
        if (classEntity.getClassCode() != null) {
            classEntity.setClassCode(classEntity.getClassCode().trim().toUpperCase());
        }
        return classRepositoryService.save(classEntity);
    }

    public List<ClassEntity> findAllClasses() {
        return classRepositoryService.findAll();
    }

    public Optional<ClassEntity> findByClassCode(String classCode) {
        if (classCode == null || classCode.isBlank()) {
            return Optional.empty();
        }
        return classRepositoryService.findByClassCode(classCode.trim());
    }

    public Long countAllClasses() {
        return classRepositoryService.countAllClasses();
    }

    public boolean existsByClassCode(String classCode) {
        if (classCode == null || classCode.isBlank()) {
            return false;
        }
        return classRepositoryService.existsByClassCode(classCode.trim());
    }

    public ClassEntity createClass(String className, String classCode, String description) {
        if (className == null || className.isBlank() || classCode == null || classCode.isBlank()) {
            throw new IllegalArgumentException("Class name and class code are required");
        }
        String normalizedCode = classCode.trim().toUpperCase();
        if (existsByClassCode(normalizedCode)) {
            throw new IllegalStateException("Class code already exists");
        }
        ClassEntity classEntity = new ClassEntity();
        classEntity.setClassName(className.trim());
        classEntity.setClassCode(normalizedCode);
        classEntity.setDescription(description == null ? null : description.trim());
        return saveClass(classEntity);
    }

    public ClassEntity updateClass(String id, String className, String classCode, String description) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Class ID is required");
        }
        if (className == null || className.isBlank() || classCode == null || classCode.isBlank()) {
            throw new IllegalArgumentException("Class name and class code are required");
        }

        ClassEntity existing = findById(id.trim())
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));

        String normalizedCode = classCode.trim().toUpperCase();
        Optional<ClassEntity> duplicate = findByClassCode(normalizedCode);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(existing.getId())) {
            throw new IllegalStateException("Class code already exists");
        }

        existing.setClassName(className.trim());
        existing.setClassCode(normalizedCode);
        existing.setDescription(description == null ? null : description.trim());
        return classRepositoryService.save(existing);
    }

    public Optional<ClassEntity> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return classRepositoryService.findById(id.trim());
    }

    public void deleteClass(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Class ID is required");
        }
        String trimmedId = id.trim();
        if (findById(trimmedId).isEmpty()) {
            throw new IllegalArgumentException("Class not found");
        }
        if (userRepository.existsByClassId(trimmedId)
                || studentClassHistoryRepository.existsByClassId(trimmedId)
                || subjectAssignmentRepository.existsByClassId(trimmedId)
                || subjectRepository.existsByClassId(trimmedId)) {
            throw new IllegalStateException(
                    "Cannot delete class because students, subjects, or class history records are linked to it."
            );
        }
        classRepositoryService.delete(trimmedId);
    }
}
