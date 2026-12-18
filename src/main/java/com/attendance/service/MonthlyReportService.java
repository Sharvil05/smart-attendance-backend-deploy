// package com.attendance.service;


// import com.attendance.entity.Subject;
// import com.attendance.entity.Attendance;
// import com.attendance.entity.AttendanceToken;
// import com.attendance.entity.StudentClassHistory;
// import com.attendance.entity.User;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;

// import java.time.Instant;
// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.time.OffsetDateTime;
// import java.time.YearMonth;
// import java.time.ZoneId;
// import java.util.*;
// import com.attendance.service.JpaAttendanceTokenRepositoryService;
// import com.attendance.entity.AttendanceToken;

// @Service
// public class MonthlyReportService {

//     @Autowired
//     private SubjectService subjectService;

//     @Autowired
//     private UserService userService;

//     @Autowired
//     private StudentClassHistoryService studentClassHistoryService;

//     @Autowired
//     private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

//     @Autowired
//     private AttendanceService attendanceService;
   
//     public Map<String, Object> getMonthlyReport(
//             String teacherId,
//             String subjectId,
//             int month,
//             int year) {

//         if (month < 1 || month > 12) {
//             throw new IllegalArgumentException("Invalid month");
//         }

//         if (year < 2000 || year > LocalDate.now().getYear()) {
//             throw new IllegalArgumentException("Invalid year");
//         }

//         Subject subject = subjectService.findById(subjectId)
//                 .orElseThrow(() ->
//                         new RuntimeException("Subject not found"));

//         if (!teacherId.equals(subject.getTeacherId())) {
//             throw new RuntimeException(
//                     "You are not authorized to view this subject"
//             );
//         }

//         if (subject.getClassId() == null ||
//                 subject.getClassId().isBlank()) {
//             throw new RuntimeException(
//                     "No class is assigned to this subject"
//             );
//         }

//         YearMonth selectedMonth = YearMonth.of(year, month);

//         LocalDate monthStart = selectedMonth.atDay(1);
//         LocalDate monthEnd = selectedMonth.atEndOfMonth();

//         List<StudentClassHistory> assignments =
//                 studentClassHistoryService
//                         .getStudentsAssignedDuringMonth(
//                                 subject.getClassId(),
//                                 monthStart,
//                                 monthEnd
//                         );

//         Set<String> studentIds = new LinkedHashSet<>();

//         for (StudentClassHistory history : assignments) {
//             studentIds.add(history.getStudentId());
//         }

//         List<User> students = new ArrayList<>();

//         for (String studentId : studentIds) {
//             userService.findById(studentId).ifPresent(student -> {
//                 if (student.isStudent()
//                         && Boolean.TRUE.equals(student.getIsApproved())) {
//                     students.add(student);
//                 }
//             });
//         }

// Map<String, Object> result = new LinkedHashMap<>();

// result.put("subjectId", subject.getId());
// result.put("subjectName", subject.getSubjectName());
// result.put("classId", subject.getClassId());
// result.put("month", month);
// result.put("year", year);

// List<Map<String, Object>> studentReports = new ArrayList<>();

// for (User student : students) {
//     Map<String, Object> report = calculateStudentAttendance(
//             student,
//             subject,
//             month,
//             year
//     );

//     studentReports.add(report);
// }

//     result.put("totalStudents", students.size());
//     result.put("students", studentReports);

//     return result;
// }


// private Map<String, Object> calculateStudentAttendance(
//         User student,
//         Subject subject,
//         int month,
//         int year) {

//     ZoneId ist = ZoneId.of("Asia/Kolkata");

//     List<AttendanceToken> tokens =
//             attendanceTokenRepositoryService.findAll();

//     Set<LocalDate> classDates = new TreeSet<>();

//     for (AttendanceToken token : tokens) {
//         if (!subject.getId().equals(token.getSubjectId())
//                 || token.getCreatedAt() == null) {
//             continue;
//         }

//         LocalDate date = parseDateInIST(token.getCreatedAt(), ist);

//         if (date != null
//                 && date.getMonthValue() == month
//                 && date.getYear() == year) {
//             classDates.add(date);
//         }
//     }

//     List<Attendance> records = attendanceService.findAll();

//     Set<LocalDate> presentDates = new HashSet<>();

//     for (Attendance attendance : records) {
//         if (!student.getId().equals(attendance.getStudentId())
//                 || !subject.getId().equals(attendance.getSubjectId())
//                 || !"PRESENT".equalsIgnoreCase(attendance.getStatus())
//                 || attendance.getAttendanceDate() == null) {
//             continue;
//         }

//         LocalDate date = parseDateInIST(
//                 attendance.getAttendanceDate(), ist);

//         if (date != null && classDates.contains(date)) {
//             presentDates.add(date);
//         }
//     }

//     long total = classDates.size();
//     long present = presentDates.size();
//     long absent = Math.max(0, total - present);

//     double percentage = total == 0
//             ? 0
//             : (present * 100.0) / total;

//     List<Map<String, String>> dayWise = new ArrayList<>();

//     for (LocalDate date : classDates) {
//         Map<String, String> day = new LinkedHashMap<>();
//         day.put("date", date.toString());
//         day.put("status",
//                 presentDates.contains(date) ? "PRESENT" : "ABSENT");
//         dayWise.add(day);
//     }

//     Map<String, Object> report = new LinkedHashMap<>();

//     report.put("studentId", student.getId());
//     report.put("studentName", student.getFullName());
//     report.put("parentEmail", student.getParentEmail());
//     report.put("totalClasses", total);
//     report.put("present", present);
//     report.put("absent", absent);
//     report.put("percentage", Math.round(percentage * 100.0) / 100.0);
//     report.put("dayWise", dayWise);

//     return report;
// }

// private LocalDate parseDateInIST(String value, ZoneId ist) {
//     if (value == null || value.isBlank()) {
//         return null;
//     }

//     try {
//         return LocalDateTime.parse(value).toLocalDate();
//     } catch (Exception ignored) {
//     }

//     try {
//         return Instant.parse(value).atZone(ist).toLocalDate();
//     } catch (Exception ignored) {
//     }

//     try {
//         return OffsetDateTime.parse(value)
//                 .atZoneSameInstant(ist).toLocalDate();
//     } catch (Exception ignored) {
//     }

//     return null;
// }

// }




package com.attendance.service;

import com.attendance.entity.Subject;
import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceToken;
import com.attendance.entity.ClassEntity;
import com.attendance.entity.MonthlyReportNotification;
import com.attendance.entity.StudentClassHistory;
import com.attendance.entity.SubjectAssignment;
import com.attendance.entity.User;
import com.attendance.repository.MonthlyReportNotificationRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MonthlyReportService {

    public static final String CONSOLIDATED_SUBJECT_ID = "CONSOLIDATED";
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Value("${app.attendance.late-counts-as-present:true}")
    private boolean lateCountsAsPresent;

    @Value("${app.reports.monthly-enabled:false}")
    private boolean monthlySchedulerEnabled;

    @Autowired
    private SubjectService subjectService;

    @Autowired
    private ClassService classService;

    @Autowired
    private UserService userService;

    @Autowired
    private StudentClassHistoryService studentClassHistoryService;

    @Autowired
    private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private SubjectAssignmentService subjectAssignmentService;

    @Autowired
    private MonthlyReportNotificationRepository notificationRepository;

    @Autowired
    private EmailService emailService;

    @Autowired(required = false)
    private GeminiAiService geminiAiService;

    public boolean isLateCountsAsPresent() {
        return lateCountsAsPresent;
    }

    private boolean isAttendedStatus(String status) {
        if (status == null) return false;
        if ("PRESENT".equalsIgnoreCase(status)) return true;
        return lateCountsAsPresent && "LATE".equalsIgnoreCase(status);
    }

    public Map<String, Object> getMonthlyReport(
            String teacherId,
            String subjectId,
            int month,
            int year) {

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Invalid month");
        }

        if (year < 2000 || year > LocalDate.now().getYear()) {
            throw new IllegalArgumentException("Invalid year");
        }

        Subject subject = subjectService.findById(subjectId)
                .orElseThrow(() ->
                        new RuntimeException("Subject not found"));

        // Get this teacher's assignments for the requested subject
        List<SubjectAssignment> assignments =
                subjectAssignmentService.findByTeacherId(teacherId)
                        .stream()
                        .filter(a -> subjectId.equals(a.getSubjectId()))
                        .toList();

        if (assignments.isEmpty()) {
            throw new RuntimeException(
                    "You are not authorized to view this subject");
        }

        YearMonth selectedMonth = YearMonth.of(year, month);
        LocalDate monthStart = selectedMonth.atDay(1);
        LocalDate monthEnd = selectedMonth.atEndOfMonth();

        // Collect student history from all assigned divisions
        Map<String, User> studentsMap = new LinkedHashMap<>();

        for (SubjectAssignment assignment : assignments) {

            if (assignment.getClassId() == null
                    || assignment.getDivision() == null) {
                continue;
            }

            List<StudentClassHistory> histories =
                    studentClassHistoryService
                            .getStudentsAssignedDuringMonthByDivision(
                                    assignment.getClassId(),
                                    assignment.getDivision(),
                                    monthStart,
                                    monthEnd
                            );

            for (StudentClassHistory history : histories) {

                userService.findById(history.getStudentId())
                        .filter(student ->
                                student.isStudent()
                                && Boolean.TRUE.equals(student.getIsApproved()))
                        .ifPresent(student ->
                                studentsMap.put(student.getId(), student));
            }
        }

        List<User> students = new ArrayList<>(studentsMap.values());
        List<AttendanceToken> allTokens = attendanceTokenRepositoryService.findAll();
        List<Attendance> allRecords = attendanceService.findAll();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("subjectId", subject.getId());
        result.put("subjectName", subject.getSubjectName());
        result.put("month", month);
        result.put("year", year);
        result.put("lateCountsAsPresent", lateCountsAsPresent);

        List<Map<String, Object>> studentReports = new ArrayList<>();

        for (User student : students) {
            List<StudentClassHistory> segments = resolveStudentSegmentsForMonth(
                    student, monthStart, monthEnd);

            Map<String, Object> report = calculateStudentAttendance(
                    student,
                    subject,
                    segments,
                    allTokens,
                    allRecords,
                    monthStart,
                    monthEnd
            );

            studentReports.add(report);
        }

        result.put("totalStudents", students.size());
        result.put("students", studentReports);

        return result;
    }

    private List<StudentClassHistory> resolveStudentSegmentsForMonth(
            User student,
            LocalDate monthStart,
            LocalDate monthEnd) {

        List<StudentClassHistory> history = studentClassHistoryService.getStudentHistory(student.getId())
                .stream()
                .filter(h -> h.getStartDate() != null
                        && !h.getStartDate().isAfter(monthEnd)
                        && (h.getEndDate() == null || !h.getEndDate().isBefore(monthStart)))
                .collect(Collectors.toList());

        if (!history.isEmpty()) {
            return history;
        }

        if (student.getClassId() != null && student.getAssignedDivision() != null
                && !student.getAssignedDivision().isBlank()) {
            StudentClassHistory fallback = new StudentClassHistory();
            fallback.setStudentId(student.getId());
            fallback.setClassId(student.getClassId());
            fallback.setAssignedDivision(student.getAssignedDivision().trim().toUpperCase());
            fallback.setStartDate(monthStart);
            return List.of(fallback);
        }

        return List.of();
    }

    private boolean isTokenInSegmentsOnDate(
            AttendanceToken token,
            LocalDate tokenDate,
            List<StudentClassHistory> segments) {

        if (token.getClassId() == null || token.getDivision() == null) {
            return false;
        }

        String tokenDiv = token.getDivision().trim().toUpperCase();
        for (StudentClassHistory segment : segments) {
            if (!token.getClassId().equals(segment.getClassId())) continue;
            if (segment.getAssignedDivision() == null
                    || !tokenDiv.equals(segment.getAssignedDivision().trim().toUpperCase())) continue;

            LocalDate start = segment.getStartDate();
            LocalDate end = segment.getEndDate();
            if (start != null && tokenDate.isBefore(start)) continue;
            if (end != null && tokenDate.isAfter(end)) continue;
            return true;
        }
        return false;
    }

    private Map<String, Object> calculateStudentAttendance(
            User student,
            Subject subject,
            List<StudentClassHistory> segments,
            List<AttendanceToken> allTokens,
            List<Attendance> allRecords,
            LocalDate monthStart,
            LocalDate monthEnd) {

        Set<LocalDate> classDates = new TreeSet<>();

        for (AttendanceToken token : allTokens) {
            if (!subject.getId().equals(token.getSubjectId()) || token.getCreatedAt() == null) {
                continue;
            }
            LocalDate date = parseDateInIST(token.getCreatedAt(), IST);
            if (date == null || date.isBefore(monthStart) || date.isAfter(monthEnd)) {
                continue;
            }
            if (isTokenInSegmentsOnDate(token, date, segments)) {
                classDates.add(date);
            }
        }

        Set<LocalDate> presentDates = new HashSet<>();

        for (Attendance attendance : allRecords) {
            if (!student.getId().equals(attendance.getStudentId())
                    || !subject.getId().equals(attendance.getSubjectId())
                    || !isAttendedStatus(attendance.getStatus())) {
                continue;
            }
            LocalDate date = attendance.getAttendanceDay() != null
                    ? attendance.getAttendanceDay()
                    : parseDateInIST(attendance.getAttendanceDate(), IST);

            if (date != null && classDates.contains(date)) {
                presentDates.add(date);
            }
        }

        long total = classDates.size();
        long present = presentDates.size();
        long absent = Math.max(0, total - present);

        double percentage = total == 0 ? 0.0 : Math.round((present * 10000.0) / total) / 100.0;

        List<Map<String, String>> dayWise = new ArrayList<>();
        for (LocalDate date : classDates) {
            Map<String, String> day = new LinkedHashMap<>();
            day.put("date", date.toString());
            day.put("status", presentDates.contains(date) ? "PRESENT" : "ABSENT");
            dayWise.add(day);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("studentId", student.getId());
        report.put("studentName", student.getFullName());
        report.put("zprn", student.getZprn());
        report.put("parentEmail", student.getParentEmail());
        report.put("totalClasses", total);
        report.put("present", present);
        report.put("absent", absent);
        report.put("percentage", percentage);
        report.put("dayWise", dayWise);

        return report;
    }

    public List<Map<String, Object>> generateConsolidatedMonthlyReport(int month, int year) {
        validateMonthYear(month, year);

        YearMonth ym = YearMonth.of(year, month);
        LocalDate monthStart = ym.atDay(1);
        LocalDate monthEnd = ym.atEndOfMonth();

        List<User> students = userService.findApprovedStudents();
        List<Subject> allSubjects = subjectService.findAllSubjects();
        List<ClassEntity> allClasses = classService.findAllClasses();
        List<SubjectAssignment> allAssignments = subjectAssignmentService.findAll();
        List<AttendanceToken> allTokens = attendanceTokenRepositoryService.findAll();
        List<Attendance> allAttendance = attendanceService.findAll();

        Map<String, Subject> subjectMap = allSubjects.stream()
                .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
        Map<String, ClassEntity> classMap = allClasses.stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

        List<Map<String, Object>> consolidated = new ArrayList<>();

        for (User student : students) {
            List<StudentClassHistory> segments = resolveStudentSegmentsForMonth(
                    student, monthStart, monthEnd);
            if (segments.isEmpty()) {
                continue;
            }

            // Collect enrolled subject IDs across all class/division segments in this month
            Set<String> subjectIds = new LinkedHashSet<>();
            for (StudentClassHistory segment : segments) {
                String segDiv = segment.getAssignedDivision() != null
                        ? segment.getAssignedDivision().trim().toUpperCase() : "";
                for (SubjectAssignment assignment : allAssignments) {
                    if (segment.getClassId().equals(assignment.getClassId())
                            && assignment.getDivision() != null
                            && segDiv.equals(assignment.getDivision().trim().toUpperCase())) {
                        subjectIds.add(assignment.getSubjectId());
                    }
                }
            }
            for (Attendance att : allAttendance) {
                if (!student.getId().equals(att.getStudentId()) || att.getSubjectId() == null) continue;
                LocalDate attDate = att.getAttendanceDay() != null
                        ? att.getAttendanceDay()
                        : parseDateInIST(att.getAttendanceDate(), IST);
                if (attDate != null && !attDate.isBefore(monthStart) && !attDate.isAfter(monthEnd)) {
                    subjectIds.add(att.getSubjectId());
                }
            }

            List<Map<String, Object>> subjectSummaries = new ArrayList<>();
            long overallTotal = 0;
            long overallPresent = 0;

            for (String subjectId : subjectIds) {
                Subject subject = subjectMap.get(subjectId);
                if (subject == null) continue;

                Map<String, Object> subjectReport = calculateStudentAttendance(
                        student, subject, segments, allTokens, allAttendance, monthStart, monthEnd);

                long total = ((Number) subjectReport.get("totalClasses")).longValue();
                long present = ((Number) subjectReport.get("present")).longValue();
                long absent = ((Number) subjectReport.get("absent")).longValue();
                double pct = ((Number) subjectReport.get("percentage")).doubleValue();

                overallTotal += total;
                overallPresent += present;

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("subjectId", subject.getId());
                row.put("subjectName", subject.getSubjectName());
                row.put("subjectCode", subject.getSubjectCode());
                row.put("subject", subject.getSubjectName() + " (" + subject.getSubjectCode() + ")");
                row.put("total", total);
                row.put("present", present);
                row.put("absent", absent);
                row.put("percent", pct);
                row.put("dayWise", subjectReport.get("dayWise"));
                subjectSummaries.add(row);
            }

            double overallPercentage = overallTotal == 0
                    ? 0.0
                    : Math.round((overallPresent * 10000.0) / overallTotal) / 100.0;

            String attendanceStatus;
            if (overallTotal == 0) {
                attendanceStatus = "NO_CLASSES";
            } else if (overallPercentage >= 75.0) {
                attendanceStatus = "GOOD";
            } else if (overallPercentage >= 60.0) {
                attendanceStatus = "WARNING";
            } else {
                attendanceStatus = "LOW";
            }

            StudentClassHistory latestSegment = segments.stream()
                    .max(Comparator.comparing(StudentClassHistory::getStartDate))
                    .orElse(segments.get(0));
            ClassEntity cls = classMap.get(latestSegment.getClassId());

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("studentId", student.getId());
            entry.put("studentName", student.getFullName());
            entry.put("zprn", student.getZprn());
            entry.put("parentEmail", student.getParentEmail());
            entry.put("studentEmail", student.getEmail());
            entry.put("academicYear", student.getAdmissionAcademicYear());
            entry.put("classId", latestSegment.getClassId());
            entry.put("className", cls != null ? cls.getClassName() : "N/A");
            entry.put("classCode", cls != null ? cls.getClassCode() : "N/A");
            entry.put("division", latestSegment.getAssignedDivision());
            entry.put("promotedDuringMonth", segments.size() > 1);
            entry.put("overallTotal", overallTotal);
            entry.put("overallPresent", overallPresent);
            entry.put("overallAbsent", Math.max(0, overallTotal - overallPresent));
            entry.put("overallPercentage", overallPercentage);
            entry.put("attendanceStatus", attendanceStatus);
            entry.put("subjects", subjectSummaries);
            if (geminiAiService != null && overallTotal > 0) {
                List<String> lowSubs = subjectSummaries.stream()
                        .filter(s -> ((Number) s.get("percent")).doubleValue() < 75.0)
                        .map(s -> String.valueOf(s.get("subject")))
                        .toList();
                Map<String, Object> anon = Map.of(
                        "overallTotal", overallTotal,
                        "overallPresent", overallPresent,
                        "overallPercentage", overallPercentage,
                        "promotedDuringMonth", segments.size() > 1,
                        "lowSubjects", lowSubs
                );
                entry.put("aiRemark", geminiAiService.generateParentReportRemark(anon));
            }
            consolidated.add(entry);
        }

        return consolidated;
    }

    public Map<String, Object> sendConsolidatedMonthlyReports(
            int month, int year, String triggeredBy) {
        return sendConsolidatedMonthlyReportsForStudents(null, month, year, triggeredBy);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> sendConsolidatedMonthlyReportsForStudents(
            Collection<String> filterStudentIds,
            int month,
            int year,
            String triggeredBy) {

        validateMonthYear(month, year);

        List<Map<String, Object>> reports = generateConsolidatedMonthlyReport(month, year);
        String monthYear = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;

        int sent = 0;
        int skippedAlreadySent = 0;
        int skippedNoClassesOrEmail = 0;
        int failed = 0;

        for (Map<String, Object> entry : reports) {
            String studentId = (String) entry.get("studentId");
            if (filterStudentIds != null && !filterStudentIds.contains(studentId)) {
                continue;
            }

            Optional<MonthlyReportNotification> existingOpt =
                    notificationRepository.findByStudentIdAndSubjectIdAndMonthAndYear(
                            studentId, CONSOLIDATED_SUBJECT_ID, month, year);

            if (existingOpt.isPresent()) {
                String existingStatus = existingOpt.get().getStatus();
                if (existingStatus == null || "SENT".equalsIgnoreCase(existingStatus)) {
                    skippedAlreadySent++;
                    continue;
                }
            }

            long overallTotal = ((Number) entry.get("overallTotal")).longValue();
            List<Map<String, Object>> subjectRowsRaw =
                    (List<Map<String, Object>>) entry.get("subjects");
            if (overallTotal == 0 || subjectRowsRaw == null || subjectRowsRaw.isEmpty()) {
                skippedNoClassesOrEmail++;
                continue;
            }

            String parentEmail = (String) entry.get("parentEmail");
            if (parentEmail == null || parentEmail.isBlank()) {
                saveNotificationRecord(
                        existingOpt.orElse(null),
                        studentId, month, year, triggeredBy,
                        "FAILED", null, "Missing parent email");
                failed++;
                continue;
            }

            List<Map<String, String>> emailRows = new ArrayList<>();
            for (Map<String, Object> sRow : subjectRowsRaw) {
                long total = ((Number) sRow.get("total")).longValue();
                if (total == 0) continue;

                Map<String, String> row = new LinkedHashMap<>();
                row.put("subject", String.valueOf(sRow.get("subject")));
                row.put("total", String.valueOf(total));
                row.put("present", String.valueOf(sRow.get("present")));
                row.put("absent", String.valueOf(sRow.get("absent")));
                row.put("percent", String.valueOf(sRow.get("percent")));

                List<Map<String, String>> dayWise =
                        (List<Map<String, String>>) sRow.get("dayWise");
                StringBuilder dayWiseText = new StringBuilder();
                if (dayWise != null) {
                    for (Map<String, String> d : dayWise) {
                        if (dayWiseText.length() > 0) dayWiseText.append(",");
                        dayWiseText.append(d.get("date")).append(":").append(d.get("status"));
                    }
                }
                row.put("dayWise", dayWiseText.toString());
                emailRows.add(row);
            }

            if (emailRows.isEmpty()) {
                skippedNoClassesOrEmail++;
                continue;
            }

            String aiRemark = entry.get("aiRemark") != null ? String.valueOf(entry.get("aiRemark")) : null;
            boolean ok = emailService.sendMonthlyAttendanceReport(
                    List.of(parentEmail.trim()),
                    String.valueOf(entry.get("studentName")),
                    entry.get("zprn") != null ? String.valueOf(entry.get("zprn")) : null,
                    entry.get("academicYear") != null ? String.valueOf(entry.get("academicYear")) : null,
                    entry.get("className") != null ? String.valueOf(entry.get("className")) : null,
                    entry.get("division") != null ? String.valueOf(entry.get("division")) : null,
                    String.valueOf(entry.get("overallPercentage")),
                    String.valueOf(entry.get("attendanceStatus")),
                    monthYear,
                    emailRows,
                    aiRemark
            );

            if (ok) {
                saveNotificationRecord(
                        existingOpt.orElse(null),
                        studentId, month, year, triggeredBy,
                        "SENT", parentEmail.trim(), null);
                sent++;
            } else {
                saveNotificationRecord(
                        existingOpt.orElse(null),
                        studentId, month, year, triggeredBy,
                        "FAILED", parentEmail.trim(), "SMTP delivery failed or mail sender not configured");
                failed++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("month", month);
        result.put("year", year);
        result.put("monthYear", monthYear);
        result.put("lateCountsAsPresent", lateCountsAsPresent);
        result.put("sent", sent);
        result.put("skipped", skippedAlreadySent + skippedNoClassesOrEmail);
        result.put("skippedAlreadySent", skippedAlreadySent);
        result.put("skippedNoClasses", skippedNoClassesOrEmail);
        result.put("failed", failed);
        result.put("message", "Consolidated monthly parent report processed: " + sent + " sent, "
                + skippedAlreadySent + " already notified, " + failed + " failed.");
        return result;
    }

    private void saveNotificationRecord(
            MonthlyReportNotification existing,
            String studentId,
            int month,
            int year,
            String triggeredBy,
            String status,
            String recipientEmail,
            String errorMessage) {

        MonthlyReportNotification notification = existing != null
                ? existing : new MonthlyReportNotification();
        notification.setStudentId(studentId);
        notification.setSubjectId(CONSOLIDATED_SUBJECT_ID);
        notification.setMonth(month);
        notification.setYear(year);
        notification.setSentBy(triggeredBy);
        notification.setSentAt(LocalDateTime.now(IST));
        notification.setStatus(status);
        notification.setRecipientEmail(recipientEmail);
        notification.setErrorMessage(errorMessage);
        notificationRepository.save(notification);
    }

    public List<Map<String, Object>> getNotificationStatuses(int month, int year) {
        validateMonthYear(month, year);
        Map<String, User> userMap = userService.findApprovedStudents().stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        return notificationRepository
                .findBySubjectIdAndMonthAndYearOrderBySentAtDesc(
                        CONSOLIDATED_SUBJECT_ID, month, year)
                .stream()
                .map(n -> {
                    User student = userMap.get(n.getStudentId());
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", n.getId());
                    row.put("studentId", n.getStudentId());
                    row.put("studentName", student != null ? student.getFullName() : "Unknown");
                    row.put("zprn", student != null ? student.getZprn() : null);
                    row.put("recipientEmail", n.getRecipientEmail());
                    row.put("month", n.getMonth());
                    row.put("year", n.getYear());
                    row.put("status", n.getStatus() != null ? n.getStatus() : "SENT");
                    row.put("sentAt", n.getSentAt());
                    row.put("sentBy", n.getSentBy());
                    row.put("errorMessage", n.getErrorMessage());
                    return row;
                })
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "${app.reports.monthly-cron:0 0 9 1 * ?}", zone = "Asia/Kolkata")
    public void scheduledConsolidatedMonthlyReport() {
        if (!monthlySchedulerEnabled) {
            return;
        }
        YearMonth previousMonth = YearMonth.now(IST).minusMonths(1);
        sendConsolidatedMonthlyReports(
                previousMonth.getMonthValue(),
                previousMonth.getYear(),
                "SYSTEM_SCHEDULER"
        );
    }

    private void validateMonthYear(int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Invalid month (must be 1-12)");
        }
        int maxYear = LocalDate.now(IST).getYear() + 1;
        if (year < 2000 || year > maxYear) {
            throw new IllegalArgumentException("Invalid year");
        }
    }

    private LocalDate parseDateInIST(String value, ZoneId ist) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return LocalDateTime.parse(value).toLocalDate();
        } catch (Exception ignored) {
        }

        try {
            return Instant.parse(value).atZone(ist).toLocalDate();
        } catch (Exception ignored) {
        }

        try {
            return OffsetDateTime.parse(value)
                    .atZoneSameInstant(ist).toLocalDate();
        } catch (Exception ignored) {
        }

        return null;
    }
}
