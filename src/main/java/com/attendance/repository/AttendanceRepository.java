package com.attendance.repository;

import com.attendance.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;

public interface AttendanceRepository extends JpaRepository<Attendance, String> {
    List<Attendance> findByStudentId(String id);
    List<Attendance> findBySubjectId(String id);
    List<Attendance> findByStudentIdAndSubjectId(String student, String subject);
    Optional<Attendance> findByStudentIdAndSubjectIdAndAttendanceDay(String studentId, String subjectId, LocalDate attendanceDay);
    boolean existsByStudentIdAndSubjectIdAndAttendanceDay(String studentId, String subjectId, LocalDate attendanceDay);
    boolean existsBySubjectId(String subjectId);
    boolean existsByStudentId(String studentId);
    long countByStudentIdAndSubjectId(String student, String subject);
    long countByStudentIdAndSubjectIdAndStatus(String student, String subject, String status);
}
