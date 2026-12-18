package com.attendance.service;

import com.attendance.entity.User;
import com.attendance.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class JpaUserRepositoryService {
    private final UserRepository r;

    public JpaUserRepositoryService(UserRepository r) {
        this.r = r;
    }

    public User save(User u) {
        return r.save(u);
    }

    public Optional<User> findById(String id) {
        return r.findById(id);
    }

    public Optional<User> findByUsername(String v) {
        return r.findByUsername(v);
    }

    public Optional<User> findByEmail(String v) {
        return r.findByEmail(v);
    }

    public List<User> findByRoleId(Integer v) {
        return r.findByRoleId(v);
    }

    public List<User> findByRoleIdAndIsApproved(Integer a, Boolean b) {
        return r.findByRoleIdAndIsApproved(a, b);
    }

    public Long countByRoleId(Integer v) {
        return r.countByRoleId(v);
    }

    public Long countByRoleIdAndIsApproved(Integer a, Boolean b) {
        return r.countByRoleIdAndIsApproved(a, b);
    }

    public boolean existsByUsername(String v) {
        return r.existsByUsername(v);
    }

    public boolean existsByEmail(String v) {
        return r.existsByEmail(v);
    }

    public List<User> findAll() {
        return r.findAll();
    }

    public void delete(String id) {
        r.deleteById(id);
    }

    public List<User> findStudentsByClassId(String classId) {
    return r.findByRoleIdAndClassId(2, classId);
}

public Optional<User> findByZprn(String zprn) {
    return r.findByZprn(zprn);
}

public boolean existsByZprn(String zprn) {
    return r.existsByZprn(zprn);
}
}