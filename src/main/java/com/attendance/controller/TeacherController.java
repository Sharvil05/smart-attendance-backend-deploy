//package com.attendance.controller;
//
//import com.attendance.entity.Attendance;
//import com.attendance.entity.AttendanceToken;
//import com.attendance.entity.Subject;
//import com.attendance.entity.User;
//import com.attendance.service.AttendanceService;
//import com.attendance.service.AttendanceTokenService;
//import com.attendance.service.ClassService;
//import com.attendance.service.SubjectService;
//import com.attendance.service.UserService;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.*;
//
//@RestController
//@RequestMapping("/api/teacher")
//public class TeacherController {
//
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private SubjectService subjectService;
//
//    @Autowired
//    private AttendanceService attendanceService;
//
//    @Autowired
//    private AttendanceTokenService attendanceTokenService;
//
//    @Autowired
//    private ClassService classService;
//
//    private String buildFrontendQrUrl(HttpServletRequest request, String tokenValue) {
//        String origin = request.getHeader("Origin");
//        if (origin == null || origin.isBlank()) {
//            origin = "http://localhost:5173";
//        }
//        return origin + "/student/mark-attendance-qr?token=" + tokenValue;
//    }
//
//    @GetMapping("/dashboard")
//    public ResponseEntity<?> dashboard(Authentication authentication) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            User teacher = userService.findByUsername(authentication.getName()).orElse(null);
//            if (teacher == null || !teacher.isTeacher()) {
//                response.put("error", "Access denied");
//                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
//            }
//
//            List<User> pending = userService.findPendingStudents();
//            List<User> approved = userService.findApprovedStudents();
//
//            response.put("teacher", teacher);
//            response.put("subjects", subjectService.findByTeacher(teacher));
//            response.put("pendingStudents", pending != null ? pending : new ArrayList<>());
//            response.put("approvedStudents", approved != null ? approved : new ArrayList<>());
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "An error occurred: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    @PostMapping("/approve-student/{studentId}")
//    public ResponseEntity<?> approveStudent(@PathVariable String studentId) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            userService.approveStudent(studentId);
//            response.put("message", "Student approved successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to approve student: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    @GetMapping("/add-subject")
//    public ResponseEntity<?> addSubjectData(Authentication authentication) {
//        Map<String, Object> response = new HashMap<>();
//        User teacher = userService.findByUsername(authentication.getName()).orElse(null);
//        response.put("teacher", teacher);
//        response.put("classes", classService.findAllClasses());
//        response.put("defaultSubjects", subjectService.findAllDefaultSubjects());
//        response.put("allSubjects", subjectService.findAllSubjects());
//        return ResponseEntity.ok(response);
//    }
//
//    @PostMapping("/add-subject")
//    public ResponseEntity<?> addSubject(
//            Authentication authentication,
//            @RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            User teacher = userService.findByUsername(authentication.getName()).orElse(null);
//            if (teacher == null) {
//                response.put("error", "Unauthorized");
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
//            }
//
//            Subject subject = new Subject();
//            subject.setSubjectName(payload.get("subjectName"));
//            subject.setSubjectCode(payload.get("subjectCode"));
//            subject.setDescription(payload.get("description"));
//            subject.setTeacherId(teacher.getId());
//            subject.setClassId(payload.get("classId"));
//            subjectService.saveSubject(subject);
//
//            response.put("message", "Subject added successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to add subject: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//        }
//    }
//
//    @GetMapping("/view-attendance/{subjectId}")
//    public ResponseEntity<?> viewAttendance(
//            @PathVariable String subjectId,
//            Authentication authentication) {
//        Map<String, Object> response = new HashMap<>();
//        User teacher = userService.findByUsername(authentication.getName()).orElse(null);
//        if (teacher == null) {
//            response.put("error", "Unauthorized");
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
//        }
//
//        Optional<Subject> subjectOpt = subjectService.findById(subjectId)
//                .filter(subject -> subject.getTeacherId() != null && subject.getTeacherId().equals(teacher.getId()));
//        if (subjectOpt.isEmpty()) {
//            response.put("error", "Subject not found or access denied");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//        }
//
//        Subject subject = subjectOpt.get();
//        List<Attendance> attendanceList = attendanceService.findBySubject(subject);
//        Map<String, User> studentMap = new HashMap<>();
//        for (Attendance attendance : attendanceList) {
//            if (attendance.getStudentId() != null && !studentMap.containsKey(attendance.getStudentId())) {
//                userService.findById(attendance.getStudentId()).ifPresent(student ->
//                        studentMap.put(attendance.getStudentId(), student)
//                );
//            }
//        }
//
//        response.put("subject", subject);
//        response.put("attendanceList", attendanceList);
//        response.put("studentMap", studentMap);
//        attendanceTokenService.getLatestActiveTokenForSubject(subject)
//                .ifPresent(token -> response.put("activeToken", token));
//
//        return ResponseEntity.ok(response);
//    }
//
//    @PostMapping("/subjects/{subjectId}/generate-qr")
//    public ResponseEntity<?> generateQrCode(
//            @PathVariable String subjectId,
//            Authentication authentication,
//            HttpServletRequest request,
//            @RequestBody(required = false) Map<String, Object> payload) {
//        Map<String, Object> response = new HashMap<>();
//        User teacher = userService.findByUsername(authentication.getName()).orElse(null);
//        if (teacher == null) {
//            response.put("error", "Unauthorized");
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
//        }
//
//        Optional<Subject> subjectOpt = subjectService.findById(subjectId)
//                .filter(subject -> subject.getTeacherId() != null && subject.getTeacherId().equals(teacher.getId()));
//        if (subjectOpt.isEmpty()) {
//            response.put("error", "Subject not found or access denied");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//        }
//
//        Double teacherLatitude = null;
//        Double teacherLongitude = null;
//        if (payload != null) {
//            if (payload.get("teacherLatitude") != null && !payload.get("teacherLatitude").toString().isBlank()) {
//                teacherLatitude = Double.valueOf(payload.get("teacherLatitude").toString());
//            }
//            if (payload.get("teacherLongitude") != null && !payload.get("teacherLongitude").toString().isBlank()) {
//                teacherLongitude = Double.valueOf(payload.get("teacherLongitude").toString());
//            }
//        }
//
//        Subject subject = subjectOpt.get();
//        AttendanceToken token = attendanceTokenService.generateToken(teacher, subject, teacherLatitude, teacherLongitude);
//        String qrUrl = buildFrontendQrUrl(request, token.getToken());
//
//        response.put("message", "QR code generated successfully!");
//        response.put("subject", subject);
//        response.put("qrToken", token.getToken());
//        response.put("qrExpiresAt", token.getExpiresAt());
//        response.put("qrUrl", qrUrl);
//        return ResponseEntity.ok(response);
//    }
//
//    @GetMapping("/subjects/{subjectId}/qr")
//    public ResponseEntity<?> viewQrData(
//            @PathVariable String subjectId,
//            Authentication authentication,
//            HttpServletRequest request) {
//        Map<String, Object> response = new HashMap<>();
//        User teacher = userService.findByUsername(authentication.getName()).orElse(null);
//        if (teacher == null) {
//            response.put("error", "Unauthorized");
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
//        }
//
//        Optional<Subject> subjectOpt = subjectService.findById(subjectId)
//                .filter(subject -> subject.getTeacherId() != null && subject.getTeacherId().equals(teacher.getId()));
//        if (subjectOpt.isEmpty()) {
//            response.put("error", "Subject not found or access denied");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//        }
//
//        Subject subject = subjectOpt.get();
//        response.put("subject", subject);
//
//        attendanceTokenService.getLatestActiveTokenForSubject(subject).ifPresent(token -> {
//            response.put("qrToken", token.getToken());
//            response.put("qrExpiresAt", token.getExpiresAt());
//            response.put("qrUrl", buildFrontendQrUrl(request, token.getToken()));
//        });
//
//        return ResponseEntity.ok(response);
//    }
//}

package com.attendance.controller;

import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceToken;
import com.attendance.entity.ClassEntity;
import com.attendance.entity.MonthlyReportNotification;
import com.attendance.entity.StudentClassHistory;
import com.attendance.entity.Subject;
import com.attendance.entity.SubjectAssignment;
import com.attendance.entity.User;
import com.attendance.repository.MonthlyReportNotificationRepository;
import com.attendance.service.AttendanceInsightsService;
import com.attendance.service.AttendanceService;
import com.attendance.service.AttendanceTokenService;
import com.attendance.service.ClassService;
import com.attendance.service.EmailService;
import com.attendance.service.GeminiAiService;
import com.attendance.service.JpaAttendanceTokenRepositoryService;
import com.attendance.service.MonthlyReportService;
import com.attendance.service.StudentClassHistoryService;
import com.attendance.service.SubjectAssignmentService;
import com.attendance.service.SubjectService;
import com.attendance.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Autowired
    private UserService userService;

    @Autowired
    private SubjectService subjectService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private AttendanceTokenService attendanceTokenService;

    @Autowired
    private ClassService classService;

    @Autowired
    private MonthlyReportService monthlyReportService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private MonthlyReportNotificationRepository notificationRepository;

    @Autowired
    private SubjectAssignmentService subjectAssignmentService;

    @Autowired
    private StudentClassHistoryService studentClassHistoryService;

    @Autowired
    private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

    @Autowired(required = false)
    private AttendanceInsightsService attendanceInsightsService;

    @Autowired(required = false)
    private GeminiAiService geminiAiService;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String configuredFrontendUrl;

    private String buildFrontendQrUrl(HttpServletRequest request, String tokenValue) {
        String origin = request.getHeader("Origin");
        if (origin == null || origin.isBlank()) {
            origin = configuredFrontendUrl;
        }
        return origin + "/student/mark-attendance-qr?token=" + tokenValue;
    }

    private Map<String, Object> toSafeUserMap(User user, StudentClassHistory activeHistory, ClassEntity cls) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("fullName", user.getFullName());
        map.put("email", user.getEmail());
        map.put("roleId", user.getRoleId());
        map.put("isApproved", Boolean.TRUE.equals(user.getIsApproved()));
        map.put("createdAt", user.getCreatedAt());
        if (user.isStudent()) {
            String classId = activeHistory != null ? activeHistory.getClassId() : user.getClassId();
            String division = activeHistory != null ? activeHistory.getAssignedDivision() : user.getAssignedDivision();
            map.put("zprn", user.getZprn());
            map.put("department", user.getDepartment());
            map.put("admissionAcademicYear", user.getAdmissionAcademicYear());
            map.put("requestedStudyYear", user.getRequestedStudyYear());
            map.put("requestedDivision", user.getRequestedDivision());
            map.put("classId", classId);
            map.put("assignedDivision", division);
            map.put("className", cls != null ? cls.getClassName() : null);
            map.put("classCode", cls != null ? cls.getClassCode() : null);
        }
        return map;
    }

    private LocalDate parseDateInIST(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim()).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception ignored) {
        }
        try {
            return Instant.parse(value.trim()).atZone(IST).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return OffsetDateTime.parse(value.trim()).atZoneSameInstant(IST).toLocalDate();
        } catch (Exception ignored) {
        }
        return null;
    }

@GetMapping("/dashboard")
public ResponseEntity<?> dashboard(Authentication authentication) {

    Map<String, Object> response = new HashMap<>();

    try {
        User teacher = userService.findByUsername(authentication.getName())
                .orElse(null);

        if (teacher == null || !teacher.isTeacher()) {
            response.put("error", "Access denied");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Authoritative teacher-subject-class-division assignments
        List<SubjectAssignment> assignments =
                subjectAssignmentService.findByTeacherId(teacher.getId());

        Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

        Set<String> subjectIds = new LinkedHashSet<>();
        List<Subject> teacherSubjects = new ArrayList<>();
        Map<String, Subject> subjectById = new HashMap<>();

        for (SubjectAssignment assignment : assignments) {
            if (assignment.getSubjectId() != null) {
                Subject subj = subjectById.computeIfAbsent(
                        assignment.getSubjectId(),
                        id -> subjectService.findById(id).orElse(null)
                );
                if (subj != null && subjectIds.add(subj.getId())) {
                    teacherSubjects.add(subj);
                }
            }
        }

        List<Map<String, Object>> enrichedAssignments = new ArrayList<>();
        for (SubjectAssignment a : assignments) {
            ClassEntity cls = classMap.get(a.getClassId());
            Subject subj = subjectById.get(a.getSubjectId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", a.getId());
            item.put("subjectId", a.getSubjectId());
            item.put("teacherId", a.getTeacherId());
            item.put("classId", a.getClassId());
            item.put("division", a.getDivision());
            item.put("className", cls != null ? cls.getClassName() : null);
            item.put("classCode", cls != null ? cls.getClassCode() : null);
            item.put("subjectName", subj != null ? subj.getSubjectName() : null);
            item.put("subjectCode", subj != null ? subj.getSubjectCode() : null);
            enrichedAssignments.add(item);
        }

        Map<String, Map<String, Object>> pendingMap = new LinkedHashMap<>();
        Map<String, Map<String, Object>> approvedMap = new LinkedHashMap<>();
        Map<String, StudentClassHistory> currentHistoryMap = new HashMap<>();

        List<User> allPending = userService.findPendingStudents();
        List<User> allApproved = userService.findApprovedStudents();

        for (User student : allPending) {
            StudentClassHistory current = studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);
            String stuClassId = current != null ? current.getClassId() : student.getClassId();
            String stuDivision = current != null ? current.getAssignedDivision() : student.getAssignedDivision();
            if (stuClassId == null || stuDivision == null) continue;

            boolean matchesTeacher = assignments.stream().anyMatch(a ->
                    stuClassId.equals(a.getClassId()) && stuDivision.equalsIgnoreCase(a.getDivision()));
            if (matchesTeacher) {
                pendingMap.put(student.getId(), toSafeUserMap(student, current, classMap.get(stuClassId)));
            }
        }

        for (User student : allApproved) {
            StudentClassHistory current = studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);
            String stuClassId = current != null ? current.getClassId() : student.getClassId();
            String stuDivision = current != null ? current.getAssignedDivision() : student.getAssignedDivision();
            if (stuClassId == null || stuDivision == null) continue;

            boolean matchesTeacher = assignments.stream().anyMatch(a ->
                    stuClassId.equals(a.getClassId()) && stuDivision.equalsIgnoreCase(a.getDivision()));
            if (matchesTeacher) {
                if (current != null) currentHistoryMap.put(student.getId(), current);
                approvedMap.put(student.getId(), toSafeUserMap(student, current, classMap.get(stuClassId)));
            }
        }

        response.put("teacher", toSafeUserMap(teacher, null, null));
        response.put("subjects", teacherSubjects);
        response.put("subjectAssignments", enrichedAssignments);
        response.put("classes", new ArrayList<>(classMap.values()));
        response.put("classMap", classMap);
        response.put("pendingStudents", new ArrayList<>(pendingMap.values()));
        response.put("approvedStudents", new ArrayList<>(approvedMap.values()));

        if (attendanceInsightsService != null) {
            List<Map<String, Object>> atRiskStudents = attendanceInsightsService.computeAtRiskStudentsForAssignments(
                    assignments, allApproved, currentHistoryMap, subjectById,
                    attendanceTokenRepositoryService.findAll(), attendanceService.findAll());
            response.put("atRiskStudents", atRiskStudents);
        }
        response.put("geminiConfigured", geminiAiService != null && geminiAiService.isGeminiConfigured());

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        response.put("error", "Unable to load teacher dashboard.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

@GetMapping("/students")
public ResponseEntity<?> getAssignedStudents(
        @RequestParam(required = false) String classId,
        @RequestParam(required = false) String division,
        @RequestParam(required = false) String subjectId,
        Authentication authentication) {

    Map<String, Object> response = new HashMap<>();
    User teacher = userService.findByUsername(authentication.getName()).orElse(null);
    if (teacher == null || !teacher.isTeacher()) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
    }

    List<SubjectAssignment> assignments = subjectAssignmentService.findByTeacherId(teacher.getId());
    if (classId != null && !classId.isBlank() && division != null && !division.isBlank()) {
        String normDiv = division.trim().toUpperCase();
        boolean authorized = assignments.stream().anyMatch(a ->
                classId.equals(a.getClassId()) && normDiv.equalsIgnoreCase(a.getDivision()));
        if (!authorized) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "You are not assigned to this class and division"));
        }
        assignments = assignments.stream()
                .filter(a -> classId.equals(a.getClassId()) && normDiv.equalsIgnoreCase(a.getDivision()))
                .toList();
    }

    Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
            .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

    List<AttendanceToken> allTokens = attendanceTokenRepositoryService.findAll();
    List<Attendance> allAttendance = attendanceService.findAll();

    List<Map<String, Object>> students = new ArrayList<>();
    for (User student : userService.findApprovedStudents()) {
        StudentClassHistory current = studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);
        String stuClassId = current != null ? current.getClassId() : student.getClassId();
        String stuDivision = current != null ? current.getAssignedDivision() : student.getAssignedDivision();
        if (stuClassId == null || stuDivision == null) continue;

        List<SubjectAssignment> matchingAssignments = assignments.stream()
                .filter(a -> stuClassId.equals(a.getClassId()) && stuDivision.equalsIgnoreCase(a.getDivision()))
                .filter(a -> subjectId == null || subjectId.isBlank() || subjectId.equals(a.getSubjectId()))
                .toList();
        if (matchingAssignments.isEmpty()) continue;

        Set<String> targetSubjectIds = matchingAssignments.stream()
                .map(SubjectAssignment::getSubjectId)
                .collect(Collectors.toSet());

        // Count unique lecture dates held for this student's class & division across target subjects
        long totalSessions = 0;
        long attendedSessions = 0;
        for (String subId : targetSubjectIds) {
            Set<LocalDate> sessionDates = new HashSet<>();
            for (AttendanceToken t : allTokens) {
                if (!subId.equals(t.getSubjectId())) continue;
                if (t.getClassId() != null && !stuClassId.equals(t.getClassId())) continue;
                if (t.getDivision() != null && !stuDivision.equalsIgnoreCase(t.getDivision())) continue;
                LocalDate d = parseDateInIST(t.getCreatedAt());
                if (d != null) sessionDates.add(d);
            }
            Set<LocalDate> presentDates = new HashSet<>();
            for (Attendance att : allAttendance) {
                if (!student.getId().equals(att.getStudentId()) || !subId.equals(att.getSubjectId())) continue;
                if (!"PRESENT".equalsIgnoreCase(att.getStatus()) && !"LATE".equalsIgnoreCase(att.getStatus())) continue;
                LocalDate d = parseDateInIST(att.getAttendanceDate());
                if (d != null) presentDates.add(d);
            }
            totalSessions += sessionDates.size();
            attendedSessions += presentDates.size();
        }

        double pct = totalSessions > 0 ? Math.round((attendedSessions * 1000.0) / totalSessions) / 10.0 : 0.0;
        Map<String, Object> row = toSafeUserMap(student, current, classMap.get(stuClassId));
        row.put("totalSessions", totalSessions);
        row.put("attendedSessions", attendedSessions);
        row.put("attendancePercentage", pct);
        students.add(row);
    }

    response.put("students", students);
    response.put("total", students.size());
    return ResponseEntity.ok(response);
}

@PostMapping("/approve-student/{studentId}")
public ResponseEntity<?> approveStudent(
        @PathVariable String studentId,
        Authentication authentication) {

    Map<String, Object> response = new HashMap<>();

    try {
        User teacher = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (!teacher.isTeacher()) {
            response.put("error", "Access denied");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        User student = userService.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.isStudent()) {
            response.put("error", "User is not a student");
            return ResponseEntity.badRequest().body(response);
        }

        StudentClassHistory current = studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);
        String studentClassId = current != null ? current.getClassId() : student.getClassId();
        String studentDivision = current != null ? current.getAssignedDivision() : student.getAssignedDivision();

        if (studentClassId == null || studentClassId.isBlank()
                || studentDivision == null || studentDivision.isBlank()) {
            response.put("error", "Assign both class and division to the student before approval");
            return ResponseEntity.badRequest().body(response);
        }

        if (student.getZprn() == null || student.getZprn().isBlank()) {
            response.put("error", "Student ZPRN must be present before approval");
            return ResponseEntity.badRequest().body(response);
        }

        boolean authorizedClass = !subjectAssignmentService
                .findByTeacherIdAndClassIdAndDivision(
                        teacher.getId(),
                        studentClassId,
                        studentDivision.trim().toUpperCase()
                ).isEmpty();

        if (!authorizedClass) {
            response.put("error", "You are not authorized to approve this student");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (Boolean.TRUE.equals(student.getIsApproved())) {
            response.put("message", "Student is already approved");
            return ResponseEntity.ok(response);
        }

        userService.approveStudent(studentId);

        response.put("message", "Student approved successfully!");
        return ResponseEntity.ok(response);

    } catch (RuntimeException e) {
        response.put("error", e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}

@GetMapping("/add-subject")
public ResponseEntity<?> addSubjectData(Authentication authentication) {

    Map<String, Object> response = new HashMap<>();

    User teacher = userService.findByUsername(authentication.getName())
            .orElse(null);

    if (teacher == null || !teacher.isTeacher()) {
        response.put("error", "Unauthorized teacher");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    response.put("teacher", toSafeUserMap(teacher, null, null));
    response.put("classes", classService.findAllClasses());
    response.put("defaultSubjects", subjectService.findAllDefaultSubjects());
    response.put("allSubjects", subjectService.findAllSubjects());

    return ResponseEntity.ok(response);
}

@PostMapping("/add-subject")
@Transactional
public ResponseEntity<?> addSubject(
        Authentication authentication,
        @RequestBody Map<String, String> payload) {

    Map<String, Object> response = new HashMap<>();

    try {
        User teacher = userService.findByUsername(authentication.getName())
                .orElse(null);

        if (teacher == null || !teacher.isTeacher()) {
            response.put("error", "Unauthorized teacher");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        String classId = payload.get("classId");
        String division = payload.get("division");
        String selectedSubjectId = payload.get("selectedSubjectId");
        String subjectName = payload.get("subjectName");
        String subjectCode = payload.get("subjectCode");
        String description = payload.get("description");

        if (classId == null || classId.isBlank()) {
            response.put("error", "Please select a class");
            return ResponseEntity.badRequest().body(response);
        }

        if (division == null || division.isBlank()) {
            response.put("error", "Please enter a division");
            return ResponseEntity.badRequest().body(response);
        }

        if (classService.findById(classId.trim()).isEmpty()) {
            response.put("error", "Selected class does not exist");
            return ResponseEntity.badRequest().body(response);
        }

        classId = classId.trim();
        division = division.trim().toUpperCase();

        if (!division.matches("[A-Z0-9_-]{1,20}")) {
            response.put("error", "Invalid division. Use letters or numbers.");
            return ResponseEntity.badRequest().body(response);
        }

        Subject subject;

        // CASE 1: Reuse an existing subject across any class/division via SubjectAssignment
        if (selectedSubjectId != null && !selectedSubjectId.isBlank()) {

            subject = subjectService.findById(selectedSubjectId.trim())
                    .orElse(null);

            if (subject == null) {
                response.put("error", "Selected subject does not exist");
                return ResponseEntity.badRequest().body(response);
            }

        } else {

            // CASE 2: Create a new subject
            if (subjectName == null || subjectName.isBlank()
                    || subjectCode == null || subjectCode.isBlank()) {

                response.put("error", "Subject name and subject code are required");
                return ResponseEntity.badRequest().body(response);
            }

            String normalizedCode = subjectCode.trim().toUpperCase();

            Optional<Subject> existingSubject = subjectService.findBySubjectCode(normalizedCode);

            if (existingSubject.isPresent()) {
                Subject found = existingSubject.get();
                if (found.getSubjectName() != null
                        && found.getSubjectName().trim().equalsIgnoreCase(subjectName.trim())) {
                    // Reuse matching existing subject seamlessly for this class and division
                    subject = found;
                } else {
                    response.put("error", "Subject code '" + normalizedCode + "' already exists for \""
                            + found.getSubjectName() + "\". Select it from Existing Subject or use a new code.");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }
            } else {
                subject = new Subject();
                subject.setSubjectName(subjectName.trim());
                subject.setSubjectCode(normalizedCode);
                subject.setDescription(description == null ? "" : description.trim());
                subject.setClassId(classId);
                subject.setTeacherId(null);

                subject = subjectService.saveSubject(subject);
            }
        }

        boolean alreadyAssigned =
                subjectAssignmentService.existsAssignment(
                        subject.getId(),
                        teacher.getId(),
                        classId,
                        division
                );

        if (alreadyAssigned) {
            response.put("error", "This subject is already assigned to you for this class and division.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        SubjectAssignment assignment = new SubjectAssignment();
        assignment.setSubjectId(subject.getId());
        assignment.setTeacherId(teacher.getId());
        assignment.setClassId(classId);
        assignment.setDivision(division);

        assignment = subjectAssignmentService.save(assignment);

        response.put("message", "Subject assigned successfully!");
        response.put("subject", subject);
        response.put("assignment", assignment);

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        response.put("error", "Failed to assign subject: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}

@GetMapping("/view-attendance/{subjectId}")
public ResponseEntity<?> viewAttendance(
        @PathVariable String subjectId,
        @RequestParam(required = false) String classId,
        @RequestParam(required = false) String division,
        @RequestParam(required = false) String date,
        Authentication authentication) {

    Map<String, Object> response = new HashMap<>();

    User teacher = userService.findByUsername(authentication.getName()).orElse(null);

    if (teacher == null || !teacher.isTeacher()) {
        response.put("error", "Unauthorized");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    Optional<Subject> subjectOpt = subjectService.findById(subjectId);

    if (subjectOpt.isEmpty()) {
        response.put("error", "Subject not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    Subject subject = subjectOpt.get();

    List<SubjectAssignment> assignments =
            subjectAssignmentService.findByTeacherId(teacher.getId())
                    .stream()
                    .filter(a -> subjectId.equals(a.getSubjectId()))
                    .toList();

    if (assignments.isEmpty()) {
        response.put("error", "You are not assigned to this subject");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    if ((classId != null && !classId.isBlank()) != (division != null && !division.isBlank())) {
        response.put("error", "Provide both classId and division");
        return ResponseEntity.badRequest().body(response);
    }

    String selectedClassId = (classId != null && !classId.isBlank()) ? classId.trim() : null;
    String normalizedDivision = (division != null && !division.isBlank()) ? division.trim().toUpperCase() : null;

    if (selectedClassId != null) {
        boolean authorized = assignments.stream().anyMatch(a ->
                selectedClassId.equals(a.getClassId())
                        && normalizedDivision.equalsIgnoreCase(a.getDivision())
        );

        if (!authorized) {
            response.put("error", "You are not assigned to this class and division");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
    }

    LocalDate filterDate = null;
    if (date != null && !date.isBlank()) {
        filterDate = parseDateInIST(date);
        if (filterDate == null) {
            response.put("error", "Invalid date format. Use yyyy-MM-dd");
            return ResponseEntity.badRequest().body(response);
        }
    }

    List<SubjectAssignment> targetAssignments = selectedClassId != null
            ? assignments.stream()
                .filter(a -> selectedClassId.equals(a.getClassId()) && normalizedDivision.equalsIgnoreCase(a.getDivision()))
                .toList()
            : assignments;

    Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
            .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

    // Collect ONLY students belonging to the target assignment(s)
    Set<String> allowedStudentIds = new HashSet<>();
    Map<String, Map<String, Object>> studentMap = new LinkedHashMap<>();

    for (User student : userService.findApprovedStudents()) {
        StudentClassHistory current = studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);
        String stuClassId = current != null ? current.getClassId() : student.getClassId();
        String stuDivision = current != null ? current.getAssignedDivision() : student.getAssignedDivision();
        if (stuClassId == null || stuDivision == null) continue;

        boolean matchesTarget = targetAssignments.stream().anyMatch(a ->
                stuClassId.equals(a.getClassId()) && stuDivision.equalsIgnoreCase(a.getDivision()));
        if (matchesTarget) {
            allowedStudentIds.add(student.getId());
            studentMap.put(student.getId(), toSafeUserMap(student, current, classMap.get(stuClassId)));
        }
    }

    final LocalDate targetDate = filterDate;
    List<Attendance> attendanceList = attendanceService.findBySubject(subject)
            .stream()
            .filter(a -> {
                if (a.getClassId() != null && a.getDivision() != null) {
                    return targetAssignments.stream().anyMatch(ta ->
                            a.getClassId().equals(ta.getClassId())
                                    && a.getDivision().equalsIgnoreCase(ta.getDivision())
                    );
                }
                return allowedStudentIds.contains(a.getStudentId());
            })
            .filter(a -> {
                if (targetDate == null) return true;
                LocalDate attDate = parseDateInIST(a.getAttendanceDate());
                return targetDate.equals(attDate);
            })
            .toList();

    for (Attendance attendance : attendanceList) {
        if (attendance.getStudentId() != null && !studentMap.containsKey(attendance.getStudentId())) {
            userService.findById(attendance.getStudentId()).ifPresent(stu -> {
                StudentClassHistory current = studentClassHistoryService.getCurrentAssignment(stu.getId()).orElse(null);
                String cid = current != null ? current.getClassId() : stu.getClassId();
                studentMap.put(stu.getId(), toSafeUserMap(stu, current, cid != null ? classMap.get(cid) : null));
            });
        }
    }

    response.put("subject", subject);
    response.put("attendanceList", attendanceList);
    response.put("studentMap", studentMap);
    response.put("subjectAssignments", assignments);
    response.put("classMap", classMap);

    if (selectedClassId != null) {
        response.put("classId", selectedClassId);
        response.put("division", normalizedDivision);
        ClassEntity cls = classMap.get(selectedClassId);
        response.put("className", cls != null ? cls.getClassName() : null);
        response.put("classCode", cls != null ? cls.getClassCode() : null);

        attendanceTokenService
                .getLatestActiveTokenForSubjectAndDivision(subject, selectedClassId, normalizedDivision)
                .ifPresent(token -> response.put("activeToken", token));
    }

    return ResponseEntity.ok(response);
}



   

@PostMapping("/subjects/{subjectId}/generate-qr")
public ResponseEntity<?> generateQrCode(
        @PathVariable String subjectId,
        Authentication authentication,
        HttpServletRequest request,
        @RequestBody(required = false) Map<String, Object> payload) {

    Map<String, Object> response = new HashMap<>();

    try {
        User teacher = userService.findByUsername(authentication.getName())
                .orElse(null);

        if (teacher == null || !teacher.isTeacher()) {
            response.put("error", "Unauthorized teacher");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        if (payload == null) {
            response.put("error", "QR generation details are required");
            return ResponseEntity.badRequest().body(response);
        }

        // Read class and division.
        String classId = payload.get("classId") == null
                ? null : payload.get("classId").toString().trim();

        String division = payload.get("division") == null
                ? null : payload.get("division").toString().trim().toUpperCase();

        if (classId == null || classId.isBlank()
                || division == null || division.isBlank()) {

            response.put("error", "Class ID and division are required");
            return ResponseEntity.badRequest().body(response);
        }

        if (!division.matches("[A-Z0-9_-]{1,20}")) {
            response.put("error", "Invalid division");
            return ResponseEntity.badRequest().body(response);
        }

        // Find subject.
        Optional<Subject> subjectOpt = subjectService.findById(subjectId);

        if (subjectOpt.isEmpty()) {
            response.put("error", "Subject not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Subject subject = subjectOpt.get();

        // Verify exact teacher-subject-class-division assignment.
        boolean authorized = subjectAssignmentService
                .findByTeacherIdAndClassIdAndDivision(
                        teacher.getId(),
                        classId,
                        division
                )
                .stream()
                .anyMatch(a -> subjectId.equals(a.getSubjectId()));

        if (!authorized) {
            response.put("error",
                    "You are not assigned to this subject, class and division");

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // GPS coordinates are mandatory for geofenced attendance.
        if (payload.get("teacherLatitude") == null
                || payload.get("teacherLongitude") == null) {

            response.put("error",
                    "Teacher location is required to generate the attendance QR");

            return ResponseEntity.badRequest().body(response);
        }

        double teacherLatitude = Double.parseDouble(
                payload.get("teacherLatitude").toString()
        );

        double teacherLongitude = Double.parseDouble(
                payload.get("teacherLongitude").toString()
        );

        if (!Double.isFinite(teacherLatitude)
                || !Double.isFinite(teacherLongitude)
                || teacherLatitude < -90 || teacherLatitude > 90
                || teacherLongitude < -180 || teacherLongitude > 180) {

            response.put("error", "Invalid teacher GPS coordinates");
            return ResponseEntity.badRequest().body(response);
        }

        // Validate allowed geofence radius.
        int allowedRadius = 100;

        if (payload.get("allowedRadius") != null) {
            allowedRadius = Integer.parseInt(
                    payload.get("allowedRadius").toString()
            );
        }

        if (allowedRadius != 100 && allowedRadius != 200) {
            response.put("error",
                    "Allowed radius must be 100 or 200 metres");

            return ResponseEntity.badRequest().body(response);
        }

        // Generate a QR token valid for two minutes.
        AttendanceToken token = attendanceTokenService.generateToken(
                teacher,
                subject,
                classId,
                division,
                teacherLatitude,
                teacherLongitude,
                allowedRadius,
                Duration.ofMinutes(2)
        );

        String qrUrl = buildFrontendQrUrl(request, token.getToken());
        ClassEntity cls = classService.findById(token.getClassId()).orElse(null);

        response.put("message", "QR code generated successfully!");
        response.put("subject", subject);
        response.put("classId", token.getClassId());
        response.put("className", cls != null ? cls.getClassName() : null);
        response.put("classCode", cls != null ? cls.getClassCode() : null);
        response.put("division", token.getDivision());
        response.put("qrToken", token.getToken());
        response.put("qrExpiresAt", token.getExpiresAt());
        response.put("qrUrl", qrUrl);
        response.put("allowedRadius", token.getAllowedRadius());

        return ResponseEntity.ok(response);

    } catch (NumberFormatException e) {

        response.put("error", "Invalid GPS coordinates or radius");
        return ResponseEntity.badRequest().body(response);

    } catch (Exception e) {

        response.put("error", "Failed to generate QR code");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}

@GetMapping("/subjects/{subjectId}/qr")
public ResponseEntity<?> getActiveQrCode(
        @PathVariable String subjectId,
        @RequestParam String classId,
        @RequestParam String division,
        Authentication authentication,
        HttpServletRequest request) {

    Map<String, Object> response = new HashMap<>();

    try {
        User teacher = userService
                .findByUsername(authentication.getName())
                .orElse(null);

        if (teacher == null || !teacher.isTeacher()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Teacher access denied"));
        }

        if (classId == null || classId.isBlank()
                || division == null || division.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Class and division are required"));
        }

        division = division.trim().toUpperCase();

        Subject subject = subjectService.findById(subjectId)
                .orElse(null);

        if (subject == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Subject not found"));
        }

        boolean authorized = subjectAssignmentService
                .findByTeacherIdAndClassIdAndDivision(
                        teacher.getId(), classId, division)
                .stream()
                .anyMatch(a -> subjectId.equals(a.getSubjectId()));

        if (!authorized) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "message",
                            "You are not assigned to this subject, class and division"
                    ));
        }

        Optional<AttendanceToken> activeToken =
                attendanceTokenService.getLatestActiveTokenForSubjectAndDivision(
                        subject, classId, division);

        ClassEntity cls = classService.findById(classId).orElse(null);

        if (activeToken.isEmpty()) {
            response.put("message", "No active QR code found");
            response.put("subject", subject);
            response.put("classId", classId);
            response.put("className", cls != null ? cls.getClassName() : null);
            response.put("classCode", cls != null ? cls.getClassCode() : null);
            response.put("division", division);
            response.put("qrUrl", "");
            response.put("qrExpiresAt", null);

            return ResponseEntity.ok(response);
        }

        AttendanceToken token = activeToken.get();

        response.put("message", "Active QR code retrieved successfully");
        response.put("subject", subject);
        response.put("classId", classId);
        response.put("className", cls != null ? cls.getClassName() : null);
        response.put("classCode", cls != null ? cls.getClassCode() : null);
        response.put("division", division);
        response.put("qrToken", token.getToken());
        response.put("qrUrl", buildFrontendQrUrl(request, token.getToken()));
        response.put("qrExpiresAt", token.getExpiresAt());
        response.put("allowedRadius", token.getAllowedRadius());

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Unable to retrieve QR code"));
    }
}



    @PostMapping("/assign-student-class")
    public ResponseEntity<?> assignStudentClass(
            @RequestBody Map<String, String> payload,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User teacher = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (!teacher.isTeacher()) {
                response.put("error", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

           String studentId = payload.get("studentId");
String classId = payload.get("classId");
String assignedDivision = payload.get("assignedDivision");
String startDateValue = payload.get("startDate");

      if (studentId == null || studentId.isBlank()
        || classId == null || classId.isBlank()
        || assignedDivision == null || assignedDivision.isBlank()) {

    response.put("error",
            "Student ID, Class ID and Division are required");
    return ResponseEntity.badRequest().body(response);
}

            // Verify that the class is assigned to this teacher
String normalizedDivision = assignedDivision.trim().toUpperCase();

boolean authorizedClass = !subjectAssignmentService
        .findByTeacherIdAndClassIdAndDivision(
                teacher.getId(),
                classId,
                normalizedDivision
        ).isEmpty();

if (!authorizedClass) {
    response.put("error",
            "You are not authorized to assign students to this class and division");
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
}

            LocalDate startDate = (startDateValue == null || startDateValue.isBlank())
                    ? LocalDate.now(IST)
                    : LocalDate.parse(startDateValue);

            User updatedStudent = userService.assignStudentClass(
                    studentId,
                    classId,
                    normalizedDivision,
                    teacher.getUsername(),
                    startDate
            );

            response.put("message", "Student class assigned successfully!");
            response.put("studentId", updatedStudent.getId());
            response.put("classId", updatedStudent.getClassId());
            response.put("assignedDivision", updatedStudent.getAssignedDivision());

            return ResponseEntity.ok(response);

        } catch (java.time.format.DateTimeParseException e) {
            response.put("error", "Invalid date format. Use yyyy-MM-dd");
            return ResponseEntity.badRequest().body(response);

        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            response.put("error", "Failed to assign student class");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/monthly-report")
public ResponseEntity<?> getMonthlyReport(
        @RequestParam String subjectId,
        @RequestParam int month,
        @RequestParam int year,
        Authentication authentication) {

    Map<String, Object> response = new HashMap<>();

    try {
        User teacher = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (!teacher.isTeacher()) {
            response.put("error", "Access denied");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        Map<String, Object> report = monthlyReportService.getMonthlyReport(
                teacher.getId(),
                subjectId,
                month,
                year
        );

        return ResponseEntity.ok(report);

        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);

        } catch (Exception e) {
            response.put("error", "Failed to generate monthly report");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/notify-parents")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> notifyParents(
            @RequestBody Map<String, Object> payload,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User teacher = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (!teacher.isTeacher()) {
                response.put("error", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            if (payload.get("subjectId") == null || payload.get("month") == null || payload.get("year") == null) {
                response.put("error", "subjectId, month and year are required");
                return ResponseEntity.badRequest().body(response);
            }

            String subjectId = String.valueOf(payload.get("subjectId"));
            int month = Integer.parseInt(String.valueOf(payload.get("month")));
            int year = Integer.parseInt(String.valueOf(payload.get("year")));

            Map<String, Object> report = monthlyReportService.getMonthlyReport(
                    teacher.getId(), subjectId, month, year);

            List<Map<String, Object>> students =
                    (List<Map<String, Object>>) report.get("students");

            Set<String> studentIds = new LinkedHashSet<>();
            if (students != null) {
                for (Map<String, Object> s : students) {
                    if (s.get("studentId") != null) {
                        studentIds.add(String.valueOf(s.get("studentId")));
                    }
                }
            }

            Map<String, Object> summary = monthlyReportService.sendConsolidatedMonthlyReportsForStudents(
                    studentIds, month, year, authentication.getName());
            summary.put("totalStudents", studentIds.size());

            return ResponseEntity.ok(summary);

        } catch (NumberFormatException e) {
            response.put("error", "Invalid month or year");
            return ResponseEntity.badRequest().body(response);

        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } catch (Exception e) {
            response.put("error", "Failed to notify parents");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/notification-status")
    @SuppressWarnings("unchecked")
    public ResponseEntity<?> getNotificationStatus(
            @RequestParam String subjectId,
            @RequestParam int month,
            @RequestParam int year,
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();

        try {
            User teacher = userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (!teacher.isTeacher()) {
                response.put("error", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            // Validate that this subject belongs to the logged-in teacher
            Map<String, Object> report = monthlyReportService.getMonthlyReport(
                    teacher.getId(), subjectId, month, year);

            List<Map<String, Object>> students =
                    (List<Map<String, Object>>) report.get("students");
            Set<String> eligibleIds = new LinkedHashSet<>();
            if (students != null) {
                for (Map<String, Object> s : students) {
                    if (s.get("studentId") != null) {
                        eligibleIds.add(String.valueOf(s.get("studentId")));
                    }
                }
            }

            List<MonthlyReportNotification> notifications =
                    notificationRepository.findBySubjectIdAndMonthAndYear(
                            com.attendance.service.MonthlyReportService.CONSOLIDATED_SUBJECT_ID, month, year);

            List<String> notifiedStudentIds = notifications.stream()
                    .filter(n -> n.getStatus() == null || "SENT".equalsIgnoreCase(n.getStatus()))
                    .map(MonthlyReportNotification::getStudentId)
                    .filter(eligibleIds::contains)
                    .distinct()
                    .toList();

            response.put("subjectId", subjectId);
            response.put("month", month);
            response.put("year", year);
            response.put("totalStudents", report.get("totalStudents"));
            response.put("notifiedCount", notifiedStudentIds.size());
            response.put("notifiedStudentIds", notifiedStudentIds);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/ai-assistant")
    public ResponseEntity<?> teacherAiAssistant(
            Authentication authentication,
            @RequestBody(required = false) Map<String, String> payload) {

        User teacher = userService.findByUsername(authentication.getName()).orElse(null);
        if (teacher == null || !teacher.isTeacher()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
        }

        String question = payload != null ? payload.get("question") : null;
        if (question == null || question.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Question is required"));
        }
        if (geminiAiService == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", "AI service unavailable"));
        }

        List<SubjectAssignment> assignments = subjectAssignmentService.findByTeacherId(teacher.getId());
        Map<String, Subject> subjectById = new HashMap<>();
        for (SubjectAssignment a : assignments) {
            if (a.getSubjectId() != null) {
                subjectById.computeIfAbsent(a.getSubjectId(), id -> subjectService.findById(id).orElse(null));
            }
        }
        List<User> allApproved = userService.findApprovedStudents();
        Map<String, StudentClassHistory> currentHistoryMap = new HashMap<>();
        for (User s : allApproved) {
            studentClassHistoryService.getCurrentAssignment(s.getId()).ifPresent(h -> currentHistoryMap.put(s.getId(), h));
        }

        List<Map<String, Object>> atRiskStudents = attendanceInsightsService != null
                ? attendanceInsightsService.computeAtRiskStudentsForAssignments(
                        assignments, allApproved, currentHistoryMap, subjectById,
                        attendanceTokenRepositoryService.findAll(), attendanceService.findAll())
                : List.of();

        Map<String, Object> ctx = new LinkedHashMap<>();
        ctx.put("stats", Map.of(
                "assignedCombinations", assignments.size(),
                "uniqueSubjects", subjectById.size(),
                "atRiskAlerts", atRiskStudents.size()
        ));
        ctx.put("atRiskStudents", atRiskStudents);
        ctx.put("anomalies", List.of());

        return ResponseEntity.ok(geminiAiService.answerAttendanceQuestion(question, "TEACHER", ctx));
    }

}