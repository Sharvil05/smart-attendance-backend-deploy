package com.attendance.service;

import com.attendance.entity.*;
import com.attendance.repository.AttendanceRepository;
import org.springframework.stereotype.Service;
import java.util.*;
import java.time.*;

@Service
public class JpaAttendanceRepositoryService {
    private final AttendanceRepository r;

    public JpaAttendanceRepositoryService(AttendanceRepository r) { this.r = r; }
    public Attendance save(Attendance a) { return r.save(a); }
    public Optional<Attendance> findById(String id) { return r.findById(id); }
    public List<Attendance> findByStudent(User u) { return r.findByStudentId(u.getId()); }
    public List<Attendance> findBySubject(Subject s) { return r.findBySubjectId(s.getId()); }
    public List<Attendance> findByStudentAndSubject(User u, Subject s) {
        return r.findByStudentIdAndSubjectId(u.getId(), s.getId());
    }
    public boolean existsByStudentAndSubjectAndDay(String studentId, String subjectId, LocalDate day) {
        return r.existsByStudentIdAndSubjectIdAndAttendanceDay(studentId, subjectId, day);
    }
    public List<Attendance> findByStudentAndSubjectAndDate(User u, Subject s, LocalDateTime d) {
        LocalDate day = d.toLocalDate();
        return findByStudentAndSubject(u, s).stream().filter(a -> {
            if (day.equals(a.getAttendanceDay())) return true;
            try { return LocalDateTime.parse(a.getAttendanceDate()).toLocalDate().equals(day); }
            catch (Exception e) {
                try { return LocalDate.parse(a.getAttendanceDate()).equals(day); }
                catch (Exception ignored) { return false; }
            }
        }).toList();
    }
    public Long countByStudentAndSubject(User u, Subject s) {
        return r.countByStudentIdAndSubjectId(u.getId(), s.getId());
    }
    public Long countByStudentAndSubjectAndStatus(User u, Subject s, String st) {
        return r.countByStudentIdAndSubjectIdAndStatus(u.getId(), s.getId(), st);
    }
    public List<Attendance> findAll() { return r.findAll(); }
}