package com.attendance.repository;



import com.attendance.entity.MonthlyReportNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface MonthlyReportNotificationRepository
        extends JpaRepository<MonthlyReportNotification, String> {

    Optional<MonthlyReportNotification>
    findByStudentIdAndSubjectIdAndMonthAndYear(
            String studentId,
            String subjectId,
            int month,
            int year
    );

    List<MonthlyReportNotification> findBySubjectIdAndMonthAndYear(
        String subjectId,
        int month,
        int year
    );

    List<MonthlyReportNotification> findBySubjectIdAndMonthAndYearOrderBySentAtDesc(
        String subjectId,
        int month,
        int year
    );

    List<MonthlyReportNotification> findByMonthAndYearOrderBySentAtDesc(
        int month,
        int year
    );
}

