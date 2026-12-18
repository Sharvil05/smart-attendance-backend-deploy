package com.attendance.repository;
import com.attendance.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SubjectRepository extends JpaRepository<Subject, String> {
    Optional<Subject> findBySubjectCode(String v);
    Optional<Subject> findBySubjectCodeIgnoreCase(String v);
    List<Subject> findByTeacherId(String id);
    long countByTeacherId(String id);
    List<Subject> findByDefaultSubjectTrue();
    boolean existsByDefaultSubjectTrueAndSubjectCode(String code);
    boolean existsByClassId(String classId);
}
