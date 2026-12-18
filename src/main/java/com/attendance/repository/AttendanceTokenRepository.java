package com.attendance.repository;

import com.attendance.entity.AttendanceToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AttendanceTokenRepository extends JpaRepository<AttendanceToken, String> {
    Optional<AttendanceToken> findByTokenAndIsActiveTrue(String token);
    Optional<AttendanceToken> findByToken(String token);
    List<AttendanceToken> findBySubjectIdAndIsActiveTrue(String id);
    List<AttendanceToken> findBySubjectIdAndClassIdAndDivisionAndIsActiveTrue(String subjectId, String classId, String division);
    boolean existsBySubjectId(String subjectId);
}
