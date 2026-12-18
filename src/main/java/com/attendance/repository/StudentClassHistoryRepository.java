

package com.attendance.repository;

import com.attendance.entity.StudentClassHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentClassHistoryRepository
        extends JpaRepository<StudentClassHistory, String> {

    List<StudentClassHistory> findByStudentId(String studentId);

    List<StudentClassHistory> findByStudentIdOrderByStartDateDescCreatedAtDesc(String studentId);

    Optional<StudentClassHistory> findByStudentIdAndEndDateIsNull(String studentId);

    List<StudentClassHistory> findAllByStudentIdAndEndDateIsNullOrderByStartDateDesc(String studentId);

    List<StudentClassHistory> findByClassId(String classId);

    boolean existsByClassId(String classId);

    @Query("""
        SELECT h FROM StudentClassHistory h
        WHERE h.classId = :classId
        AND h.startDate <= :monthEnd
        AND (h.endDate IS NULL OR h.endDate >= :monthStart)
        """)
    List<StudentClassHistory> findAssignmentsOverlappingMonth(
            @Param("classId") String classId,
            @Param("monthStart") LocalDate monthStart,
            @Param("monthEnd") LocalDate monthEnd
    );

    @Query("""
    SELECT h FROM StudentClassHistory h
    WHERE h.classId = :classId
    AND UPPER(h.assignedDivision) = UPPER(:division)
    AND h.startDate <= :monthEnd
    AND (h.endDate IS NULL OR h.endDate >= :monthStart)
    """)
List<StudentClassHistory> findAssignmentsOverlappingMonthByDivision(
        @Param("classId") String classId,
        @Param("division") String division,
        @Param("monthStart") LocalDate monthStart,
        @Param("monthEnd") LocalDate monthEnd
);
}
