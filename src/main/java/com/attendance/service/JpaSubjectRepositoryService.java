package com.attendance.service;

import com.attendance.entity.*;
import com.attendance.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class JpaSubjectRepositoryService {
    private final SubjectRepository r;

    public JpaSubjectRepositoryService(SubjectRepository r) { this.r = r; }
    public Subject save(Subject s) { s.setDefaultSubject(false); return r.save(s); }
    public Optional<Subject> findById(String id) { return r.findById(id); }
    public Optional<Subject> findBySubjectCode(String c) { return r.findBySubjectCodeIgnoreCase(c); }
    public List<Subject> findByTeacher(User u) { return r.findByTeacherId(u.getId()); }
    public Long countAllSubjects() { return r.count(); }
    public Long countByTeacher(User u) { return r.countByTeacherId(u.getId()); }
    public boolean existsBySubjectCode(String c) { return r.findBySubjectCodeIgnoreCase(c).isPresent(); }
    public List<Subject> findAll() { return r.findAll(); }
    public void delete(String id) { r.deleteById(id); }
    public Subject saveDefaultSubject(Subject s) { s.setDefaultSubject(true); return r.save(s); }
    public List<Subject> findAllDefaultSubjects() { return r.findByDefaultSubjectTrue(); }
    public boolean existsDefaultSubjectByCode(String c) { return r.existsByDefaultSubjectTrueAndSubjectCode(c); }
}