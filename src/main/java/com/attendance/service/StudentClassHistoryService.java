package com.attendance.service;

import com.attendance.entity.ClassEntity;
import com.attendance.entity.StudentClassHistory;
import com.attendance.repository.StudentClassHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class StudentClassHistoryService {

    @Autowired
    private StudentClassHistoryRepository historyRepository;

    @Autowired
    private ClassService classService;

    @Transactional
    public StudentClassHistory assignClass(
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
        if (startDate == null) {
            throw new IllegalArgumentException("Start date is required");
        }

        // Verify classId refers to an actual ClassEntity database UUID (never className or classCode)
        ClassEntity classEntity = classService.findById(classId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Selected class does not exist"));
        String verifiedClassId = classEntity.getId();

        String normalizedDivision = assignedDivision.trim().toUpperCase();
        if (!normalizedDivision.matches("[A-Z0-9_-]{1,20}")) {
            throw new IllegalArgumentException("Invalid division. Use 1-20 letters, numbers, hyphens or underscores.");
        }

        List<StudentClassHistory> activeAssignments =
                historyRepository.findAllByStudentIdAndEndDateIsNullOrderByStartDateDesc(studentId);

        if (!activeAssignments.isEmpty()) {
            StudentClassHistory previous = activeAssignments.get(0);

            // Ensure only one current assignment exists per student if legacy duplicates exist
            for (int i = 1; i < activeAssignments.size(); i++) {
                StudentClassHistory extra = activeAssignments.get(i);
                extra.setEndDate(extra.getStartDate());
                historyRepository.save(extra);
            }

            boolean sameClass = Objects.equals(previous.getClassId(), verifiedClassId);
            boolean sameDivision = previous.getAssignedDivision() != null
                    && previous.getAssignedDivision().trim().equalsIgnoreCase(normalizedDivision);

            // No change in class or division
            if (sameClass && sameDivision) {
                if (!Objects.equals(previous.getAssignedDivision(), normalizedDivision)) {
                    previous.setAssignedDivision(normalizedDivision);
                    return historyRepository.save(previous);
                }
                return previous;
            }

            // Repair legacy null division in place if same class and same start date
            if (sameClass
                    && (previous.getAssignedDivision() == null || previous.getAssignedDivision().isBlank())
                    && startDate.equals(previous.getStartDate())) {
                previous.setAssignedDivision(normalizedDivision);
                previous.setAssignedBy(assignedBy);
                return historyRepository.save(previous);
            }

            // Prevent overlapping or invalid history dates
            if (!startDate.isAfter(previous.getStartDate())) {
                throw new IllegalArgumentException(
                        "New assignment start date must be after the previous assignment start date ("
                                + previous.getStartDate() + ")."
                );
            }

            // Close previous assignment without overlap
            previous.setEndDate(startDate.minusDays(1));
            historyRepository.save(previous);
        }

        // Ensure new assignment does not overlap any closed historical assignment
        List<StudentClassHistory> allHistory = historyRepository.findByStudentId(studentId);
        for (StudentClassHistory existing : allHistory) {
            if (existing.getEndDate() != null && !startDate.isAfter(existing.getEndDate())) {
                throw new IllegalArgumentException(
                        "New assignment date overlaps with an existing history record ending on "
                                + existing.getEndDate() + "."
                );
            }
            if (existing.getEndDate() == null && !startDate.isAfter(existing.getStartDate())) {
                throw new IllegalArgumentException(
                        "New assignment date must be after existing assignment start date ("
                                + existing.getStartDate() + ")."
                );
            }
        }

        StudentClassHistory history = new StudentClassHistory();
        history.setStudentId(studentId);
        history.setClassId(verifiedClassId);
        history.setAssignedDivision(normalizedDivision);
        history.setStartDate(startDate);
        history.setAssignedBy(assignedBy);

        return historyRepository.save(history);
    }

    public List<StudentClassHistory> getStudentHistory(String studentId) {
        return historyRepository.findByStudentIdOrderByStartDateDescCreatedAtDesc(studentId);
    }

    public Optional<StudentClassHistory> getCurrentAssignment(String studentId) {
        return historyRepository.findAllByStudentIdAndEndDateIsNullOrderByStartDateDesc(studentId)
                .stream()
                .findFirst();
    }

    public List<StudentClassHistory> getClassHistory(String classId) {
        return historyRepository.findByClassId(classId);
    }

    public List<StudentClassHistory> getStudentsAssignedDuringMonth(
            String classId,
            LocalDate monthStart,
            LocalDate monthEnd) {
        return historyRepository.findAssignmentsOverlappingMonth(
                classId,
                monthStart,
                monthEnd
        );
    }

    public List<StudentClassHistory> getStudentsAssignedDuringMonthByDivision(
            String classId,
            String division,
            LocalDate monthStart,
            LocalDate monthEnd) {
        return historyRepository.findAssignmentsOverlappingMonthByDivision(
                classId,
                division,
                monthStart,
                monthEnd
        );
    }
}
