package com.attendance.service;

import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceToken;
import com.attendance.entity.ClassEntity;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

/**
 * Evaluates check-in telemetry for GPS cloning / biometric borderline anomalies.
 */
@Service
public class AttendanceAuditService {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final double GPS_CLONE_DEGREE_TOLERANCE = 0.000002; // ~0.22m

    public static class AuditResult {
        private final boolean anomalyFlag;
        private final String anomalyReason;

        public AuditResult(boolean anomalyFlag, String anomalyReason) {
            this.anomalyFlag = anomalyFlag;
            this.anomalyReason = anomalyReason;
        }

        public boolean isAnomalyFlag() {
            return anomalyFlag;
        }

        public String getAnomalyReason() {
            return anomalyReason;
        }
    }

    public AuditResult evaluateCheckIn(
            User student,
            Subject subject,
            AttendanceToken token,
            Double latitude,
            Double longitude,
            double similarity,
            double matchThreshold,
            double liveScore,
            double liveThreshold,
            List<Attendance> existingSubjectRecords) {

        List<String> reasons = new ArrayList<>();

        if (Double.isFinite(similarity) && similarity < matchThreshold + 0.05) {
            reasons.add(String.format(Locale.ROOT,
                    "Borderline ArcFace similarity (%.3f vs threshold %.2f)", similarity, matchThreshold));
        }

        if (Double.isFinite(liveScore) && liveScore < liveThreshold + 0.10) {
            reasons.add(String.format(Locale.ROOT,
                    "Borderline anti-spoofing confidence (%.3f vs threshold %.2f)", liveScore, liveThreshold));
        }

        if (latitude != null && longitude != null && existingSubjectRecords != null) {
            LocalDate today = LocalDate.now(IST);
            for (Attendance prior : existingSubjectRecords) {
                if (student.getId().equals(prior.getStudentId())) {
                    continue;
                }
                boolean sameToken = token != null && token.getId() != null && token.getId().equals(prior.getTokenId());
                boolean sameDay = today.equals(prior.getAttendanceDay());
                if (!sameToken && !sameDay) {
                    continue;
                }
                if (prior.getLatitude() != null && prior.getLongitude() != null) {
                    double dLat = Math.abs(prior.getLatitude() - latitude);
                    double dLon = Math.abs(prior.getLongitude() - longitude);
                    if (dLat <= GPS_CLONE_DEGREE_TOLERANCE && dLon <= GPS_CLONE_DEGREE_TOLERANCE) {
                        reasons.add("Potential GPS spoof/clone: exact coordinates shared with another student check-in");
                        break;
                    }
                }
            }
        }

        if (reasons.isEmpty()) {
            return new AuditResult(false, null);
        }
        String joined = String.join("; ", reasons);
        if (joined.length() > 495) {
            joined = joined.substring(0, 492) + "...";
        }
        return new AuditResult(true, joined);
    }

    public List<Map<String, Object>> buildAnomalyFeed(
            List<Attendance> allRecords,
            Map<String, User> userMap,
            Map<String, Subject> subjectMap,
            Map<String, ClassEntity> classMap) {

        List<Map<String, Object>> flagged = new ArrayList<>();
        for (Attendance rec : allRecords) {
            if (!Boolean.TRUE.equals(rec.getAnomalyFlag())) {
                continue;
            }
            User stu = userMap.get(rec.getStudentId());
            Subject subj = subjectMap.get(rec.getSubjectId());
            ClassEntity cls = rec.getClassId() != null ? classMap.get(rec.getClassId()) : null;

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", rec.getId());
            item.put("studentId", rec.getStudentId());
            item.put("studentName", stu != null ? stu.getFullName() : "Unknown");
            item.put("zprn", stu != null ? stu.getZprn() : null);
            item.put("subjectName", subj != null ? subj.getSubjectName() : "Unknown");
            item.put("subjectCode", subj != null ? subj.getSubjectCode() : null);
            item.put("className", cls != null ? cls.getClassName() : null);
            item.put("classCode", cls != null ? cls.getClassCode() : null);
            item.put("division", rec.getDivision());
            item.put("attendanceDate", rec.getAttendanceDate());
            item.put("faceSimilarity", rec.getFaceSimilarity());
            item.put("livenessScore", rec.getLivenessScore());
            item.put("distanceMeters", rec.getDistanceMeters());
            item.put("livenessMode", rec.getLivenessMode());
            item.put("anomalyReason", rec.getAnomalyReason());
            flagged.add(item);
        }

        flagged.sort(Comparator.comparing(
                a -> String.valueOf(a.getOrDefault("attendanceDate", "")),
                Comparator.reverseOrder()
        ));
        return flagged;
    }
}
