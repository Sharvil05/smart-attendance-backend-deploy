// package com.attendance.service;
// import com.attendance.entity.*; import com.attendance.repository.AttendanceTokenRepository; import org.springframework.stereotype.Service; import java.util.*; import java.time.*;
// @Service public class JpaAttendanceTokenRepositoryService { private final AttendanceTokenRepository r; public JpaAttendanceTokenRepositoryService(AttendanceTokenRepository r){this.r=r;} public AttendanceToken save(AttendanceToken t){return r.save(t);} public Optional<AttendanceToken> findById(String id){return r.findById(id);} public Optional<AttendanceToken> findByTokenAndIsActiveTrue(String v){return r.findByTokenAndIsActiveTrue(v);} public List<AttendanceToken> findActiveTokensForSubject(Subject s,LocalDateTime now){return r.findBySubjectIdAndIsActiveTrue(s.getId()).stream().filter(t->{try{return t.getExpiresAt()!=null&&!LocalDateTime.parse(t.getExpiresAt()).isBefore(now);}catch(Exception e){return false;}}).sorted(Comparator.comparing(AttendanceToken::getCreatedAt,Comparator.nullsLast(Comparator.reverseOrder()))).toList();} public List<AttendanceToken> findBySubjectAndIsActiveTrueAndExpiresAtBefore(Subject s,LocalDateTime now){return r.findBySubjectIdAndIsActiveTrue(s.getId()).stream().filter(t->{try{return t.getExpiresAt()!=null&&LocalDateTime.parse(t.getExpiresAt()).isBefore(now);}catch(Exception e){return false;}}).toList();} public List<AttendanceToken> findAll(){return r.findAll();} }



package com.attendance.service;

import com.attendance.entity.*;
import com.attendance.repository.AttendanceTokenRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.time.*;

@Service
public class JpaAttendanceTokenRepositoryService {

    private final AttendanceTokenRepository r;

    public JpaAttendanceTokenRepositoryService(AttendanceTokenRepository r) {
        this.r = r;
    }

    public AttendanceToken save(AttendanceToken t) {
        return r.save(t);
    }

    public Optional<AttendanceToken> findById(String id) {
        return r.findById(id);
    }

    public Optional<AttendanceToken> findByTokenAndIsActiveTrue(String v) {
        return r.findByTokenAndIsActiveTrue(v);
    }

    public List<AttendanceToken> findActiveTokensForSubject(
            Subject s, LocalDateTime now) {

        return r.findBySubjectIdAndIsActiveTrue(s.getId())
                .stream()
                .filter(t -> isNotExpired(t, now))
                .sorted(Comparator.comparing(
                        AttendanceToken::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .toList();
    }

    // Retrieve active tokens for one specific class and division
    public List<AttendanceToken> findActiveTokensForSubjectAndDivision(
            String subjectId,
            String classId,
            String division,
            LocalDateTime now) {

        return r.findBySubjectIdAndClassIdAndDivisionAndIsActiveTrue(
                        subjectId, classId, division)
                .stream()
                .filter(t -> isNotExpired(t, now))
                .sorted(Comparator.comparing(
                        AttendanceToken::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .toList();
    }

    public List<AttendanceToken> findAllActiveTokensForSubjectAndDivision(
            String subjectId,
            String classId,
            String division) {
        return r.findBySubjectIdAndClassIdAndDivisionAndIsActiveTrue(
                subjectId, classId, division);
    }

    private boolean isNotExpired(
            AttendanceToken token,
            LocalDateTime now) {

        try {
            return token.getExpiresAt() != null
                    && !LocalDateTime.parse(token.getExpiresAt()).isBefore(now);
        } catch (Exception e) {
            return false;
        }
    }

    public List<AttendanceToken> findBySubjectAndIsActiveTrueAndExpiresAtBefore(
            Subject s, LocalDateTime now) {

        return r.findBySubjectIdAndIsActiveTrue(s.getId())
                .stream()
                .filter(t -> {
                    if (t.getExpiresAt() == null || t.getExpiresAt().isBlank()) {
                        return true;
                    }
                    try {
                        return !LocalDateTime.parse(t.getExpiresAt().trim()).isAfter(now);
                    } catch (Exception e) {
                        return true;
                    }
                })
                .toList();
    }

    public List<AttendanceToken> findAll() {
        return r.findAll();
    }
}
