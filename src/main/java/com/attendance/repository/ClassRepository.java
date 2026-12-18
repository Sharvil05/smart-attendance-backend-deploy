package com.attendance.repository;
import com.attendance.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ClassRepository extends JpaRepository<ClassEntity, String> {
    Optional<ClassEntity> findByClassCode(String v);
    Optional<ClassEntity> findByClassCodeIgnoreCase(String v);
    boolean existsByClassCode(String v);
    boolean existsByClassCodeIgnoreCase(String v);
}
