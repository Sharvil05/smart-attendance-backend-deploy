package com.attendance.service;

import com.attendance.entity.ClassEntity;
import com.attendance.repository.ClassRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class JpaClassRepositoryService {
    private final ClassRepository r;

    public JpaClassRepositoryService(ClassRepository r) { this.r = r; }
    public ClassEntity save(ClassEntity x) { return r.save(x); }
    public Optional<ClassEntity> findById(String id) { return r.findById(id); }
    public Optional<ClassEntity> findByClassCode(String c) { return r.findByClassCodeIgnoreCase(c); }
    public boolean existsByClassCode(String c) { return r.existsByClassCodeIgnoreCase(c); }
    public Long countAllClasses() { return r.count(); }
    public List<ClassEntity> findAll() { return r.findAll(); }
    public void delete(String id) { r.deleteById(id); }
}