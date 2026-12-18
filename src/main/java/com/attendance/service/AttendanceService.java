package com.attendance.service;

import com.attendance.entity.Attendance;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private JpaAttendanceRepositoryService attendanceRepositoryService;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Always use Indian Standard Time
    private static final ZoneId IST =
            ZoneId.of("Asia/Kolkata");

    public Attendance saveAttendance(Attendance attendance) {
        return attendanceRepositoryService.save(attendance);
    }

    public List<Attendance> findByStudent(User student) {
        return attendanceRepositoryService.findByStudent(student);
    }

    public List<Attendance> findBySubject(Subject subject) {
        return attendanceRepositoryService.findBySubject(subject);
    }

    public List<Attendance> findByStudentAndSubject(
            User student,
            Subject subject) {

        return attendanceRepositoryService.findByStudentAndSubject(
                student,
                subject
        );
    }

    public List<Attendance> findByStudentAndSubjectAndDate(
            User student,
            Subject subject,
            LocalDateTime date) {

        return attendanceRepositoryService.findByStudentAndSubjectAndDate(
                student,
                subject,
                date
        );
    }

    public Long countByStudentAndSubject(
            User student,
            Subject subject) {

        return attendanceRepositoryService.countByStudentAndSubject(
                student,
                subject
        );
    }

    public Long countByStudentAndSubjectAndStatus(
            User student,
            Subject subject,
            String status) {

        return attendanceRepositoryService
                .countByStudentAndSubjectAndStatus(
                        student,
                        subject,
                        status
                );
    }

    public Attendance markAttendance(
            User student,
            Subject subject,
            Double latitude,
            Double longitude,
            String locationAddress) {
        return markAttendance(student, subject, latitude, longitude, locationAddress, null);
    }

    @org.springframework.transaction.annotation.Transactional
    public Attendance markAttendance(
            User student,
            Subject subject,
            Double latitude,
            Double longitude,
            String locationAddress,
            com.attendance.entity.AttendanceToken token) {
        return markAttendance(student, subject, latitude, longitude, locationAddress, token,
                null, null, null, null, false, null);
    }

    @org.springframework.transaction.annotation.Transactional
    public Attendance markAttendance(
            User student,
            Subject subject,
            Double latitude,
            Double longitude,
            String locationAddress,
            com.attendance.entity.AttendanceToken token,
            Double faceSimilarity,
            Double livenessScore,
            Double distanceMeters,
            String livenessMode,
            boolean anomalyFlag,
            String anomalyReason) {

        // IMPORTANT: Always use IST instead of system default timezone
        LocalDateTime now = LocalDateTime.now(IST);
        java.time.LocalDate today = now.toLocalDate();

        if (attendanceRepositoryService.existsByStudentAndSubjectAndDay(student.getId(), subject.getId(), today)
                || !findByStudentAndSubjectAndDate(student, subject, now).isEmpty()) {
            throw new IllegalStateException("Attendance already marked for today");
        }

        Attendance attendance = new Attendance();
        attendance.setStudentId(student.getId());
        attendance.setSubjectId(subject.getId());
        if (token != null) {
            attendance.setClassId(token.getClassId());
            attendance.setDivision(token.getDivision());
            attendance.setTokenId(token.getId());
        }
        attendance.setAttendanceDate(now.format(DATE_FORMATTER));
        attendance.setAttendanceDay(today);
        attendance.setLatitude(latitude);
        attendance.setLongitude(longitude);
        attendance.setLocationAddress(locationAddress);
        attendance.setStatus("PRESENT");
        attendance.setFaceSimilarity(faceSimilarity);
        attendance.setLivenessScore(livenessScore);
        attendance.setDistanceMeters(distanceMeters);
        attendance.setLivenessMode(livenessMode);
        attendance.setAnomalyFlag(anomalyFlag);
        attendance.setAnomalyReason(anomalyReason);

        return saveAttendance(attendance);
    }

    public List<Attendance> findAll() {
        return attendanceRepositoryService.findAll();
    }

    public boolean hasMarkedAttendanceToday(
            User student,
            Subject subject) {

        LocalDateTime now = LocalDateTime.now(IST);
        if (attendanceRepositoryService.existsByStudentAndSubjectAndDay(
                student.getId(), subject.getId(), now.toLocalDate())) {
            return true;
        }

        List<Attendance> todayAttendance =
                findByStudentAndSubjectAndDate(student, subject, now);

        return !todayAttendance.isEmpty();
    }
}