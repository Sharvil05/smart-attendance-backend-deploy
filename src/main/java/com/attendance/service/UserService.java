package com.attendance.service;

import com.attendance.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.Optional;

import com.attendance.service.ClassService;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import com.attendance.service.FaceAttendanceVerificationService;
@Service
public class UserService {
    
    @Autowired
    private JpaUserRepositoryService userRepositoryService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String initialAdminUsername;

    @Value("${app.admin.password:}")
    private String initialAdminPassword;

    @Value("${app.admin.email:admin@attendance.local}")
    private String initialAdminEmail;

    @Autowired
    private StudentClassHistoryService studentClassHistoryService;

    @Autowired
    private ClassService classService;

    @Autowired
    private FaceAttendanceVerificationService faceAttendanceVerificationService;
    
    public User saveUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepositoryService.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepositoryService.findByUsername(username);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepositoryService.findByEmail(email);
    }
    
    public List<User> findByRoleId(Integer roleId) {
        return userRepositoryService.findByRoleId(roleId);
    }
    
    public List<User> findPendingStudents() {
        return userRepositoryService.findByRoleIdAndIsApproved(2, false);
    }
    
    public List<User> findApprovedStudents() {
        return userRepositoryService.findByRoleIdAndIsApproved(2, true);
    }
    
    public List<User> findAllTeachers() {
        return userRepositoryService.findByRoleId(1);
    }
    
    public Long countTeachers() {
        return userRepositoryService.countByRoleId(1);
    }
    
    public Long countStudents() {
        return userRepositoryService.countByRoleId(2);
    }
    
    public Long countApprovedStudents() {
        return userRepositoryService.countByRoleIdAndIsApproved(2, true);
    }
    
    public User approveStudent(String studentId) {
        Optional<User> studentOpt = userRepositoryService.findById(studentId);
        if (studentOpt.isPresent()) {
            User student = studentOpt.get();
            student.setIsApproved(true);
            return userRepositoryService.save(student);
        }
        throw new RuntimeException("Student not found with id: " + studentId);
    }
    
    public boolean existsByUsername(String username) {
        return userRepositoryService.existsByUsername(username);
    }
    
    public boolean existsByEmail(String email) {
        return userRepositoryService.existsByEmail(email);
    }

    public Optional<User> findByZprn(String zprn) {
    return userRepositoryService.findByZprn(zprn);
}

public boolean existsByZprn(String zprn) {
    return userRepositoryService.existsByZprn(zprn);
}
    
    public User createDefaultAdmin() {
        Optional<User> existing = userRepositoryService.findByUsername(initialAdminUsername);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (initialAdminPassword == null || initialAdminPassword.isBlank()) {
            System.out.println("WARN: app.admin.password is unset; skipping automatic admin creation.");
            return null;
        }
        User admin = new User();
        admin.setUsername(initialAdminUsername);
        admin.setPassword(initialAdminPassword);
        admin.setEmail(initialAdminEmail);
        admin.setFullName("System Administrator");
        admin.setRoleId(0);
        admin.setIsApproved(true);
        return saveUser(admin);
    }
    
    public Optional<User> findById(String id) {
        return userRepositoryService.findById(id);
    }
    
    public void deleteUser(String id) {
        userRepositoryService.delete(id);
    }
    
    public User updateUser(User user) {
        return userRepositoryService.save(user);
    }
    
    public boolean resetPassword(String userId, String newPassword) {
        Optional<User> userOpt = userRepositoryService.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepositoryService.save(user);
            return true;
        }
        return false;
    }

    public boolean changePassword(String userId, String oldPassword, String newPassword) {
        Optional<User> userOpt = userRepositoryService.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Verify old password
            if (passwordEncoder.matches(oldPassword, user.getPassword())) {
                // Encode and set new password
                user.setPassword(passwordEncoder.encode(newPassword));
                userRepositoryService.save(user);
                return true;
            }
        }
        return false;
    }

    @Transactional
    public User assignStudentClass(
            String studentId,
            String classId,
            String assignedDivision,
            String assignedBy,
            LocalDate startDate) {

        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student ID is required");
        }
        if (classId == null || classId.isBlank()) {
            throw new IllegalArgumentException("Class ID is required");
        }
        if (assignedDivision == null || assignedDivision.isBlank()) {
            throw new IllegalArgumentException("Division is required");
        }

        User student = userRepositoryService.findById(studentId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        if (!student.isStudent()) {
            throw new IllegalArgumentException("Only students can be assigned to a class");
        }

        var classEntity = classService.findById(classId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));

        String normalizedDivision = assignedDivision.trim().toUpperCase();

        var savedHistory = studentClassHistoryService.assignClass(
                student.getId(),
                classEntity.getId(),
                normalizedDivision,
                assignedBy,
                startDate
        );

        student.setClassId(savedHistory.getClassId());
        student.setAssignedDivision(savedHistory.getAssignedDivision());

        return userRepositoryService.save(student);
    }
    public List<User> findStudentsByClassId(String classId) {
    return userRepositoryService.findStudentsByClassId(classId);
}
public List<User> findApprovedStudentsByClassIds(List<String> classIds) {
    List<User> students = new java.util.ArrayList<>();

    for (String classId : classIds) {
        students.addAll(
            userRepositoryService.findStudentsByClassId(classId)
                .stream()
                .filter(student -> Boolean.TRUE.equals(student.getIsApproved()))
                .toList()
        );
    }

    return students;
}
}
