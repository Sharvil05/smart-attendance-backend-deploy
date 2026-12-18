package com.attendance.repository;

import com.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String v);

    Optional<User> findByEmail(String v);

    List<User> findByRoleId(Integer v);

    List<User> findByRoleIdAndIsApproved(Integer r, Boolean a);

    List<User> findByRoleIdAndClassId(Integer roleId, String classId);

    long countByRoleId(Integer v);

    long countByRoleIdAndIsApproved(Integer r, Boolean a);

    boolean existsByUsername(String v);

    boolean existsByEmail(String v);

    Optional<User> findByZprn(String zprn);

    boolean existsByZprn(String zprn);

    boolean existsByClassId(String classId);
}
