package com.attendance.service;

import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceToken;
import com.attendance.entity.StudentClassHistory;
import com.attendance.entity.Subject;
import com.attendance.entity.SubjectAssignment;
import com.attendance.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * Predictive attendance risk analysis and class-recovery calculator.
 */
@Service
public class AttendanceInsightsService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Value("${app.attendance.minimum-percentage:75.0}")
    private double minimumPercentage = 75.0;

    @Value("${app.attendance.late-counts-as-present:true}")
    private boolean lateCountsAsPresent = true;

    public double getMinimumPercentage() {
        return minimumPercentage;
    }

    public Map<String, Object> analyzeSubjectMetric(String subjectName, long totalClasses, long attendedClasses) {
        Map<String, Object> metric = new LinkedHashMap<>();
        double target = Math.max(1.0, Math.min(99.0, minimumPercentage));

        if (totalClasses <= 0) {
            metric.put("riskLevel", "NO_DATA");
            metric.put("classesNeededForTarget", 0L);
            metric.put("safeSkipBudget", 0L);
            metric.put("recommendation",
                    "No sessions recorded yet for " + subjectName + ". Mark your first QR check-in to start tracking.");
            return metric;
        }

        double pct = (attendedClasses * 100.0) / totalClasses;
        double targetFrac = target / 100.0;

        long classesNeeded = 0;
        long safeSkips = 0;
        if (pct < target) {
            double raw = (targetFrac * totalClasses - attendedClasses) / (1.0 - targetFrac);
            classesNeeded = Math.max(1L, (long) Math.ceil(raw - 1e-9));
        } else {
            double rawSkips = (attendedClasses / targetFrac) - totalClasses;
            safeSkips = Math.max(0L, (long) Math.floor(rawSkips + 1e-9));
        }

        String riskLevel;
        String recommendation;
        if (pct < 65.0) {
            riskLevel = "CRITICAL";
            recommendation = String.format(
                    "Critical in %s (%.1f%%). Attend the next %d consecutive session(s) to recover above %.0f%%.",
                    subjectName, pct, classesNeeded, target);
        } else if (pct < target) {
            riskLevel = "AT_RISK";
            recommendation = String.format(
                    "Below target in %s (%.1f%%). Attend %d consecutive session(s) to cross %.0f%%.",
                    subjectName, pct, classesNeeded, target);
        } else if (safeSkips == 0) {
            riskLevel = "AT_RISK";
            recommendation = String.format(
                    "Borderline in %s (%.1f%%). Missing the next class will drop you below %.0f%%.",
                    subjectName, pct, target);
        } else {
            riskLevel = "SAFE";
            recommendation = String.format(
                    "On track in %s (%.1f%%). Safe buffer: up to %d class(es) while staying >= %.0f%%.",
                    subjectName, pct, safeSkips, target);
        }

        metric.put("riskLevel", riskLevel);
        metric.put("classesNeededForTarget", classesNeeded);
        metric.put("safeSkipBudget", safeSkips);
        metric.put("recommendation", recommendation);
        return metric;
    }

    public Map<String, Object> buildStudentAdvisor(
            long overallTotal,
            long overallAttended,
            List<Map<String, Object>> subjectStats) {

        Map<String, Object> overallMetric = analyzeSubjectMetric("Overall Attendance", overallTotal, overallAttended);
        List<Map<String, Object>> actionItems = new ArrayList<>();

        long atRiskSubjects = 0;
        long criticalSubjects = 0;

        for (Map<String, Object> row : subjectStats) {
            String risk = String.valueOf(row.getOrDefault("riskLevel", "NO_DATA"));
            if ("CRITICAL".equals(risk)) {
                criticalSubjects++;
                actionItems.add(row);
            } else if ("AT_RISK".equals(risk)) {
                atRiskSubjects++;
                actionItems.add(row);
            }
        }

        Map<String, Object> advisor = new LinkedHashMap<>();
        advisor.put("minimumRequiredPercentage", minimumPercentage);
        advisor.put("overallRiskLevel", overallMetric.get("riskLevel"));
        advisor.put("classesNeededForTarget", overallMetric.get("classesNeededForTarget"));
        advisor.put("safeSkipBudget", overallMetric.get("safeSkipBudget"));
        advisor.put("headlineRecommendation", overallMetric.get("recommendation"));
        advisor.put("atRiskSubjectCount", atRiskSubjects + criticalSubjects);
        advisor.put("criticalSubjectCount", criticalSubjects);
        advisor.put("prioritySuggestions", actionItems.stream()
                .map(s -> Map.of(
                        "subjectName", s.get("subjectName"),
                        "subjectCode", s.get("subjectCode"),
                        "percentage", s.get("percentage"),
                        "riskLevel", s.get("riskLevel"),
                        "recommendation", s.get("recommendation")
                ))
                .toList());
        return advisor;
    }

    public List<Map<String, Object>> computeAtRiskStudentsForAssignments(
            List<SubjectAssignment> assignments,
            List<User> approvedStudents,
            Map<String, StudentClassHistory> currentHistoryMap,
            Map<String, Subject> subjectMap,
            List<AttendanceToken> allTokens,
            List<Attendance> allAttendance) {

        List<Map<String, Object>> alerts = new ArrayList<>();
        if (assignments == null || approvedStudents == null) {
            return alerts;
        }

        for (User stu : approvedStudents) {
            StudentClassHistory hist = currentHistoryMap.get(stu.getId());
            String stuClassId = hist != null ? hist.getClassId() : stu.getClassId();
            String stuDiv = hist != null ? hist.getAssignedDivision() : stu.getAssignedDivision();
            if (stuClassId == null || stuDiv == null) continue;

            for (SubjectAssignment a : assignments) {
                if (!stuClassId.equals(a.getClassId()) || !stuDiv.equalsIgnoreCase(a.getDivision())) {
                    continue;
                }
                Subject subj = subjectMap.get(a.getSubjectId());
                if (subj == null) continue;

                Set<LocalDate> heldDates = new TreeSet<>();
                for (AttendanceToken t : allTokens) {
                    if (!subj.getId().equals(t.getSubjectId())) continue;
                    if (t.getClassId() != null && !stuClassId.equals(t.getClassId())) continue;
                    if (t.getDivision() != null && !stuDiv.equalsIgnoreCase(t.getDivision())) continue;
                    LocalDate d = parseDateInIST(t.getCreatedAt());
                    if (d != null) heldDates.add(d);
                }

                Set<LocalDate> attendedDates = new HashSet<>();
                for (Attendance att : allAttendance) {
                    if (!stu.getId().equals(att.getStudentId()) || !subj.getId().equals(att.getSubjectId())) continue;
                    if (!countsAsPresent(att.getStatus())) continue;
                    LocalDate d = att.getAttendanceDay() != null
                            ? att.getAttendanceDay()
                            : parseDateInIST(att.getAttendanceDate());
                    if (d != null) attendedDates.add(d);
                }

                long total = Math.max(heldDates.size(), attendedDates.size());
                long attended = attendedDates.size();
                if (total == 0) continue;

                double pct = Math.round((attended * 1000.0) / total) / 10.0;
                Map<String, Object> metric = analyzeSubjectMetric(subj.getSubjectName(), total, attended);
                String risk = String.valueOf(metric.get("riskLevel"));
                if ("CRITICAL".equals(risk) || "AT_RISK".equals(risk)) {
                    Map<String, Object> alert = new LinkedHashMap<>();
                    alert.put("studentId", stu.getId());
                    alert.put("studentName", stu.getFullName());
                    alert.put("zprn", stu.getZprn());
                    alert.put("classId", stuClassId);
                    alert.put("division", stuDiv.trim().toUpperCase());
                    alert.put("subjectId", subj.getId());
                    alert.put("subjectName", subj.getSubjectName());
                    alert.put("subjectCode", subj.getSubjectCode());
                    alert.put("totalClasses", total);
                    alert.put("attended", attended);
                    alert.put("percentage", pct);
                    alert.put("riskLevel", risk);
                    alert.put("classesNeededForTarget", metric.get("classesNeededForTarget"));
                    alert.put("recommendation", metric.get("recommendation"));
                    alerts.add(alert);
                }
            }
        }

        alerts.sort(Comparator.comparingDouble(a -> ((Number) a.get("percentage")).doubleValue()));
        return alerts;
    }

    private boolean countsAsPresent(String status) {
        if (status == null) return false;
        if ("PRESENT".equalsIgnoreCase(status)) return true;
        return lateCountsAsPresent && "LATE".equalsIgnoreCase(status);
    }

    private LocalDate parseDateInIST(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String text = raw.trim();
        try {
            return Instant.parse(text).atZone(IST).toLocalDate();
        } catch (Exception ignored) {}
        try {
            return OffsetDateTime.parse(text).atZoneSameInstant(IST).toLocalDate();
        } catch (Exception ignored) {}
        try {
            return LocalDateTime.parse(text).toLocalDate();
        } catch (Exception ignored) {}
        try {
            return LocalDate.parse(text.length() > 10 ? text.substring(0, 10) : text);
        } catch (Exception ignored) {
            return null;
        }
    }
}
