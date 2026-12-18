
package com.attendance.controller;

import ai.onnxruntime.OrtException;
import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceToken;
import com.attendance.entity.ClassEntity;
import com.attendance.entity.StudentClassHistory;
import com.attendance.entity.Subject;
import com.attendance.entity.SubjectAssignment;
import com.attendance.entity.User;
import com.attendance.service.AttendanceAuditService;
import com.attendance.service.AttendanceInsightsService;
import com.attendance.service.AttendanceService;
import com.attendance.service.AttendanceTokenService;
import com.attendance.service.ClassService;
import com.attendance.service.FaceAttendanceVerificationService;
import com.attendance.service.FaceLivenessService;
import com.attendance.service.JpaAttendanceTokenRepositoryService;
import com.attendance.service.StudentClassHistoryService;
import com.attendance.service.SubjectAssignmentService;
import com.attendance.service.SubjectService;
import com.attendance.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private final UserService userService;
    private final AttendanceTokenService attendanceTokenService;
    private final SubjectService subjectService;
    private final SubjectAssignmentService subjectAssignmentService;
    private final StudentClassHistoryService studentClassHistoryService;
    private final FaceAttendanceVerificationService faceVerificationService;
    private final AttendanceService attendanceService;
    private final ClassService classService;
    private final JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

    @Value("${app.face.match-threshold:0.45}")
    private String faceMatchThresholdValue;

    @Value("${app.face.live-threshold:0.55}")
    private String faceLiveThresholdValue;

    @Value("${app.attendance.late-counts-as-present:true}")
    private boolean lateCountsAsPresent;

    @Autowired(required = false)
    private AttendanceInsightsService attendanceInsightsService;

    @Autowired(required = false)
    private AttendanceAuditService attendanceAuditService;

    public StudentController(
            UserService userService,
            AttendanceTokenService attendanceTokenService,
            SubjectService subjectService,
            SubjectAssignmentService subjectAssignmentService,
            StudentClassHistoryService studentClassHistoryService,
            FaceAttendanceVerificationService faceVerificationService,
            AttendanceService attendanceService,
            ClassService classService,
            JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService) {

        this.userService = userService;
        this.attendanceTokenService = attendanceTokenService;
        this.subjectService = subjectService;
        this.subjectAssignmentService = subjectAssignmentService;
        this.studentClassHistoryService = studentClassHistoryService;
        this.faceVerificationService = faceVerificationService;
        this.attendanceService = attendanceService;
        this.classService = classService;
        this.attendanceTokenRepositoryService = attendanceTokenRepositoryService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return error(HttpStatus.UNAUTHORIZED, "Please login first.");
        }

        Optional<User> studentOpt = userService.findByUsername(authentication.getName());
        if (studentOpt.isEmpty()) {
            return error(HttpStatus.UNAUTHORIZED, "Student account not found.");
        }

        User student = studentOpt.get();
        if (!student.isStudent()) {
            return error(HttpStatus.FORBIDDEN, "Only students can access the student dashboard.");
        }

        if (!Boolean.TRUE.equals(student.getIsApproved())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "approved", false,
                    "error", "Your account is pending Admin verification and approval."
            ));
        }

        StudentClassHistory currentAssignment =
                studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);

        String classId = currentAssignment != null ? currentAssignment.getClassId() : student.getClassId();
        String division = currentAssignment != null
                ? currentAssignment.getAssignedDivision()
                : student.getAssignedDivision();

        ClassEntity currentClass = (classId != null && !classId.isBlank())
                ? classService.findById(classId).orElse(null)
                : null;

        List<SubjectAssignment> classAssignments =
                (classId != null && !classId.isBlank() && division != null && !division.isBlank())
                        ? subjectAssignmentService.findByClassIdAndDivision(classId, division)
                        : List.of();

        Map<String, Subject> subjectMap = new LinkedHashMap<>();
        Map<String, Map<String, Object>> teacherMap = new LinkedHashMap<>();
        List<Map<String, Object>> subjects = new ArrayList<>();

        for (SubjectAssignment assignment : classAssignments) {
            Subject subject = subjectService.findById(assignment.getSubjectId()).orElse(null);
            if (subject == null) continue;

            subjectMap.put(subject.getId(), subject);

            String teacherName = "N/A";
            if (assignment.getTeacherId() != null) {
                User teacher = userService.findById(assignment.getTeacherId()).orElse(null);
                if (teacher != null) {
                    teacherName = teacher.getFullName();
                    teacherMap.put(teacher.getId(), Map.of(
                            "id", teacher.getId(),
                            "fullName", teacher.getFullName(),
                            "username", teacher.getUsername()
                    ));
                }
            }

            Map<String, Object> subDto = new LinkedHashMap<>();
            subDto.put("id", subject.getId());
            subDto.put("subjectName", subject.getSubjectName());
            subDto.put("subjectCode", subject.getSubjectCode());
            subDto.put("description", subject.getDescription());
            subDto.put("teacherId", assignment.getTeacherId());
            subDto.put("teacherName", teacherName);
            subDto.put("classId", assignment.getClassId());
            subDto.put("division", assignment.getDivision());
            subjects.add(subDto);
        }

        List<Attendance> rawAttendance = attendanceService.findByStudent(student);
        List<AttendanceToken> allTokens = attendanceTokenRepositoryService.findAll();

        // Enrich attendance list (also include any historical subjects the student attended)
        List<Map<String, Object>> attendanceList = new ArrayList<>();
        for (Attendance rec : rawAttendance) {
            Subject subj = rec.getSubjectId() != null ? subjectMap.get(rec.getSubjectId()) : null;
            if (subj == null && rec.getSubjectId() != null) {
                subj = subjectService.findById(rec.getSubjectId()).orElse(null);
                if (subj != null) subjectMap.put(subj.getId(), subj);
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rec.getId());
            row.put("studentId", rec.getStudentId());
            row.put("subjectId", rec.getSubjectId());
            row.put("subjectName", subj != null ? subj.getSubjectName() : "N/A");
            row.put("subjectCode", subj != null ? subj.getSubjectCode() : "N/A");
            row.put("attendanceDate", rec.getAttendanceDate());
            row.put("attendanceDay", rec.getAttendanceDay() != null ? rec.getAttendanceDay().toString() : null);
            row.put("status", rec.getStatus());
            row.put("locationAddress", rec.getLocationAddress());
            row.put("classId", rec.getClassId());
            row.put("division", rec.getDivision());
            attendanceList.add(row);
        }
        attendanceList.sort(Comparator.comparing(
                r -> String.valueOf(r.getOrDefault("attendanceDate", "")),
                Comparator.reverseOrder()
        ));

        // Subject-wise & Overall stats for current class + division
        List<Map<String, Object>> subjectStats = new ArrayList<>();
        long overallHeld = 0;
        long overallAttended = 0;

        YearMonth currentMonth = YearMonth.now(IST);
        long monthlyHeld = 0;
        long monthlyAttended = 0;

        for (Map<String, Object> subDto : subjects) {
            String subId = String.valueOf(subDto.get("id"));
            Set<LocalDate> heldDates = new TreeSet<>();
            Set<LocalDate> monthHeldDates = new TreeSet<>();

            for (AttendanceToken token : allTokens) {
                if (!subId.equals(token.getSubjectId())) continue;
                if (token.getClassId() != null && !classId.equals(token.getClassId())) continue;
                if (token.getDivision() != null && !division.equalsIgnoreCase(token.getDivision())) continue;
                LocalDate d = parseDateInIST(token.getCreatedAt());
                if (d != null) {
                    heldDates.add(d);
                    if (YearMonth.from(d).equals(currentMonth)) {
                        monthHeldDates.add(d);
                    }
                }
            }

            Set<LocalDate> attendedDates = new HashSet<>();
            Set<LocalDate> monthAttendedDates = new HashSet<>();
            for (Attendance rec : rawAttendance) {
                if (!subId.equals(rec.getSubjectId())) continue;
                if (!countsAsPresent(rec.getStatus())) continue;
                LocalDate d = rec.getAttendanceDay() != null
                        ? rec.getAttendanceDay()
                        : parseDateInIST(rec.getAttendanceDate());
                if (d != null) {
                    attendedDates.add(d);
                    if (YearMonth.from(d).equals(currentMonth)) {
                        monthAttendedDates.add(d);
                    }
                }
            }

            long total = Math.max(heldDates.size(), attendedDates.size());
            long attended = attendedDates.size();
            long absent = Math.max(0, total - attended);
            double pct = total > 0 ? Math.round((attended * 1000.0) / total) / 10.0 : 0.0;

            overallHeld += total;
            overallAttended += attended;

            long mTotal = Math.max(monthHeldDates.size(), monthAttendedDates.size());
            monthlyHeld += mTotal;
            monthlyAttended += monthAttendedDates.size();

            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("subjectId", subId);
            stat.put("subjectName", subDto.get("subjectName"));
            stat.put("subjectCode", subDto.get("subjectCode"));
            stat.put("teacherName", subDto.get("teacherName"));
            stat.put("totalClasses", total);
            stat.put("attended", attended);
            stat.put("absent", absent);
            stat.put("percentage", pct);
            stat.put("status", resolveAttendanceStatus(pct, total));
            if (attendanceInsightsService != null) {
                stat.putAll(attendanceInsightsService.analyzeSubjectMetric(
                        String.valueOf(subDto.get("subjectName")), total, attended));
            }
            subjectStats.add(stat);
        }

        double overallPct = overallHeld > 0 ? Math.round((overallAttended * 1000.0) / overallHeld) / 10.0 : 0.0;
        double monthlyPct = monthlyHeld > 0 ? Math.round((monthlyAttended * 1000.0) / monthlyHeld) / 10.0 : 0.0;

        Map<String, Object> studentProfile = new LinkedHashMap<>();
        studentProfile.put("id", student.getId());
        studentProfile.put("username", student.getUsername());
        studentProfile.put("fullName", student.getFullName());
        studentProfile.put("email", student.getEmail());
        studentProfile.put("parentEmail", student.getParentEmail());
        studentProfile.put("zprn", student.getZprn());
        studentProfile.put("department", student.getDepartment());
        studentProfile.put("admissionAcademicYear", student.getAdmissionAcademicYear());
        studentProfile.put("requestedStudyYear", student.getRequestedStudyYear());
        studentProfile.put("approved", Boolean.TRUE.equals(student.getIsApproved()));
        studentProfile.put("classId", classId);
        studentProfile.put("className", currentClass != null ? currentClass.getClassName() : null);
        studentProfile.put("classCode", currentClass != null ? currentClass.getClassCode() : null);
        studentProfile.put("assignedDivision", division);
        studentProfile.put("academicPeriodStart",
                currentAssignment != null && currentAssignment.getStartDate() != null
                        ? currentAssignment.getStartDate().toString()
                        : null);

        List<Map<String, Object>> monthlySummaries = List.of(Map.of(
                "month", String.format("%04d-%02d", currentMonth.getYear(), currentMonth.getMonthValue()),
                "monthNumber", currentMonth.getMonthValue(),
                "year", currentMonth.getYear(),
                "totalClasses", monthlyHeld,
                "totalMarked", attendanceList.stream()
                        .filter(a -> {
                            Object dayObj = a.get("attendanceDay");
                            LocalDate d = (dayObj instanceof LocalDate ld)
                                    ? ld
                                    : parseDateInIST(a.get("attendanceDate") != null
                                            ? String.valueOf(a.get("attendanceDate")) : null);
                            return d != null && d.getYear() == currentMonth.getYear()
                                    && d.getMonthValue() == currentMonth.getMonthValue();
                        }).count(),
                "attended", monthlyAttended,
                "absent", Math.max(0, monthlyHeld - monthlyAttended),
                "percentage", monthlyPct,
                "status", resolveAttendanceStatus(monthlyPct, monthlyHeld)
        ));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("student", studentProfile);
        response.put("classEntity", currentClass);
        response.put("subjects", subjects);
        response.put("attendanceList", attendanceList);
        response.put("subjectMap", subjectMap);
        response.put("teacherMap", teacherMap);
        response.put("subjectStats", subjectStats);
        Map<String, Object> overallSummaryMap = Map.of(
                "totalClasses", overallHeld,
                "totalSessions", overallHeld,
                "attended", overallAttended,
                "attendedCount", overallAttended,
                "absent", Math.max(0, overallHeld - overallAttended),
                "percentage", overallPct,
                "overallPercentage", overallPct,
                "status", resolveAttendanceStatus(overallPct, overallHeld)
        );
        response.put("stats", overallSummaryMap);
        response.put("overallSummary", overallSummaryMap);
        response.put("monthlySummary", monthlySummaries);
        response.put("currentMonthSummary", monthlySummaries.get(0));
        response.put("lateCountsAsPresent", lateCountsAsPresent);
        if (attendanceInsightsService != null) {
            response.put("aiInsights",
                    attendanceInsightsService.buildStudentAdvisor(overallHeld, overallAttended, subjectStats));
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/view-attendance")
    public ResponseEntity<?> viewAttendance(
            @RequestParam(required = false) String subjectId,
            @RequestParam(required = false) String date,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return error(HttpStatus.UNAUTHORIZED, "Please login first.");
        }

        Optional<User> studentOpt = userService.findByUsername(authentication.getName());
        if (studentOpt.isEmpty()) {
            return error(HttpStatus.UNAUTHORIZED, "Student account not found.");
        }

        User student = studentOpt.get();
        if (!student.isStudent()) {
            return error(HttpStatus.FORBIDDEN, "Only students can view student attendance.");
        }

        if (!Boolean.TRUE.equals(student.getIsApproved())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "approved", false,
                    "error", "Your account is pending Admin verification and approval."
            ));
        }

        LocalDate filterDate = null;
        if (date != null && !date.isBlank()) {
            filterDate = parseDateInIST(date);
            if (filterDate == null) {
                return error(HttpStatus.BAD_REQUEST, "Invalid date format. Use yyyy-MM-dd.");
            }
        }

        StudentClassHistory currentAssignment =
                studentClassHistoryService.getCurrentAssignment(student.getId()).orElse(null);
        String classId = currentAssignment != null ? currentAssignment.getClassId() : student.getClassId();
        String division = currentAssignment != null
                ? currentAssignment.getAssignedDivision()
                : student.getAssignedDivision();

        Map<String, String> subjectTeacherNameMap = new HashMap<>();
        Map<String, Map<String, Object>> teacherMap = new LinkedHashMap<>();
        if (classId != null && division != null) {
            for (SubjectAssignment a : subjectAssignmentService.findByClassIdAndDivision(classId, division)) {
                if (a.getTeacherId() != null) {
                    userService.findById(a.getTeacherId()).ifPresent(t -> {
                        subjectTeacherNameMap.put(a.getSubjectId(), t.getFullName());
                        teacherMap.put(t.getId(), Map.of(
                                "id", t.getId(),
                                "fullName", t.getFullName(),
                                "username", t.getUsername()
                        ));
                    });
                }
            }
        }

        Map<String, Subject> subjectMap = new LinkedHashMap<>();
        List<Map<String, Object>> attendanceList = new ArrayList<>();
        final LocalDate targetDate = filterDate;

        List<Attendance> rawRecords = attendanceService.findByStudent(student);
        for (Attendance rec : rawRecords) {
            if (subjectId != null && !subjectId.isBlank() && !subjectId.equals(rec.getSubjectId())) {
                continue;
            }
            LocalDate recDate = rec.getAttendanceDay() != null
                    ? rec.getAttendanceDay()
                    : parseDateInIST(rec.getAttendanceDate());
            if (targetDate != null && !targetDate.equals(recDate)) {
                continue;
            }

            Subject subj = rec.getSubjectId() != null
                    ? subjectMap.computeIfAbsent(rec.getSubjectId(), id -> subjectService.findById(id).orElse(null))
                    : null;

            String teacherName = subjectTeacherNameMap.get(rec.getSubjectId());
            if (teacherName == null && subj != null && subj.getTeacherId() != null) {
                teacherName = userService.findById(subj.getTeacherId()).map(User::getFullName).orElse("N/A");
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rec.getId());
            row.put("subjectId", rec.getSubjectId());
            row.put("subjectName", subj != null ? subj.getSubjectName() : "N/A");
            row.put("subjectCode", subj != null ? subj.getSubjectCode() : "N/A");
            row.put("teacherName", teacherName != null ? teacherName : "N/A");
            row.put("attendanceDate", rec.getAttendanceDate());
            row.put("attendanceDay", recDate != null ? recDate.toString() : null);
            row.put("status", rec.getStatus());
            row.put("locationAddress", rec.getLocationAddress());
            attendanceList.add(row);
        }

        attendanceList.sort(Comparator.comparing(
                r -> String.valueOf(r.getOrDefault("attendanceDate", "")),
                Comparator.reverseOrder()
        ));

        return ResponseEntity.ok(Map.of(
                "attendanceList", attendanceList,
                "subjectMap", subjectMap,
                "teacherMap", teacherMap
        ));
    }

    @PostMapping(
            value = "/mark-attendance-qr",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> markAttendanceQr(
            @RequestParam String tokenValue,
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false) String locationAddress,
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "challengeImage", required = false) MultipartFile challengeImage,
            @RequestParam(value = "challengeType", required = false) String challengeType,
            Authentication authentication) {

        try {

            // 1. Verify authentication
            if (authentication == null ||
                    !authentication.isAuthenticated()) {

                return error(
                        HttpStatus.UNAUTHORIZED,
                        "Please login first."
                );
            }

            // 2. Find logged-in student
            Optional<User> studentOptional =
                    userService.findByUsername(
                            authentication.getName()
                    );

            if (studentOptional.isEmpty()) {
                return error(
                        HttpStatus.UNAUTHORIZED,
                        "Student account not found."
                );
            }

            User student = studentOptional.get();

            if (!student.isStudent()) {
                return error(
                        HttpStatus.FORBIDDEN,
                        "Only students can mark attendance."
                );
            }

            if (!Boolean.TRUE.equals(student.getIsApproved())) {
                return error(
                        HttpStatus.FORBIDDEN,
                        "Your account is not approved yet."
                );
            }

            // 3. Validate QR token
            if (tokenValue == null || tokenValue.isBlank()) {
                return error(
                        HttpStatus.BAD_REQUEST,
                        "QR token is missing."
                );
            }

            Optional<AttendanceToken> tokenOptional =
                    attendanceTokenService.getActiveToken(tokenValue);

            if (tokenOptional.isEmpty()) {
                return error(
                        HttpStatus.BAD_REQUEST,
                        "QR token is invalid, expired or inactive."
                );
            }

            AttendanceToken token = tokenOptional.get();

            if (token.getClassId() == null ||
                    token.getClassId().isBlank() ||
                    token.getDivision() == null ||
                    token.getDivision().isBlank()) {

                return error(
                        HttpStatus.BAD_REQUEST,
                        "QR token has invalid class or division details."
                );
            }

            // 4. Verify student's current class and division
            var currentAssignment =
                    studentClassHistoryService.getCurrentAssignment(
                            student.getId()
                    );

            if (currentAssignment.isEmpty()) {
                return error(
                        HttpStatus.FORBIDDEN,
                        "Your class has not been assigned yet."
                );
            }

            String studentClass =
                    currentAssignment.get().getClassId();

            String studentDivision =
                    currentAssignment.get().getAssignedDivision();

            if (!same(studentClass, token.getClassId()) ||
                    !same(studentDivision, token.getDivision())) {

                log.warn("Class/division mismatch for student {}: studentClass={}, studentDivision={}, tokenClass={}, tokenDivision={}",
                        student.getId(), studentClass, studentDivision, token.getClassId(), token.getDivision());

                return error(
                        HttpStatus.FORBIDDEN,
                        "This QR code is not assigned to your class or division."
                );
            }

            // 5. Verify teacher-subject-class-division assignment
            boolean assignmentExists =
                    subjectAssignmentService.existsAssignment(
                            token.getSubjectId(),
                            token.getTeacherId(),
                            token.getClassId(),
                            token.getDivision().trim().toUpperCase()
                    );

            if (!assignmentExists) {
                return error(
                        HttpStatus.FORBIDDEN,
                        "Invalid teacher and subject assignment."
                );
            }

            // 6. Find subject
            Optional<Subject> subjectOptional =
                    subjectService.findById(token.getSubjectId());

            if (subjectOptional.isEmpty()) {
                return error(
                        HttpStatus.NOT_FOUND,
                        "Subject not found."
                );
            }

            Subject subject = subjectOptional.get();

            // 7. Validate GPS coordinates
            if (!validCoordinates(latitude, longitude) ||
                    !validCoordinates(
                            token.getTeacherLatitude(),
                            token.getTeacherLongitude()
                    )) {

                return error(
                        HttpStatus.BAD_REQUEST,
                        "Invalid student or teacher location."
                );
            }

            Integer allowedRadius = token.getAllowedRadius();

            if (allowedRadius == null || allowedRadius <= 0) {
                return error(
                        HttpStatus.BAD_REQUEST,
                        "Invalid attendance location radius."
                );
            }

            double distance = calculateDistance(
                    latitude,
                    longitude,
                    token.getTeacherLatitude(),
                    token.getTeacherLongitude()
            );

            if (distance > allowedRadius) {
                return error(
                        HttpStatus.FORBIDDEN,
                        String.format(
                                "You are outside the permitted attendance location (%.0fm away, max %dm).",
                                distance, allowedRadius
                        )
                );
            }

            // 8. Validate captured face image
            if (image == null || image.isEmpty()) {
                return error(
                        HttpStatus.BAD_REQUEST,
                        "Please capture your face image."
                );
            }

            if (image.getSize() > 5 * 1024 * 1024) {
                return error(
                        HttpStatus.BAD_REQUEST,
                        "Face image must not exceed 5 MB."
                );
            }

            byte[] imageBytes = image.getBytes();

            // 9. Validate face verification thresholds
            double faceThreshold;
            double liveThreshold;

            try {
                faceThreshold = Double.parseDouble(
                        faceMatchThresholdValue.trim()
                );

                liveThreshold = Double.parseDouble(
                        faceLiveThresholdValue.trim()
                );

                if (!Double.isFinite(faceThreshold) ||
                        !Double.isFinite(liveThreshold) ||
                        faceThreshold < 0 ||
                        faceThreshold > 1 ||
                        liveThreshold < 0 ||
                        liveThreshold > 1) {

                    throw new NumberFormatException();
                }

            } catch (Exception e) {
                return error(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Face verification thresholds are not configured correctly. Attendance marking is disabled."
                );
            }

            // 10. OpenCV image quality gate + ArcFace embedding verification
            double similarity;
            try {
                faceVerificationService.validateFaceImageQuality(imageBytes);
                similarity = faceVerificationService.verifyFace(student, imageBytes);
            } catch (IllegalArgumentException e) {
                return error(HttpStatus.BAD_REQUEST, e.getMessage());
            } catch (Exception e) {
                log.error("Face matching service unavailable: {}", e.getMessage());
                return error(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Face verification service is temporarily unavailable."
                );
            }

            if (!Double.isFinite(similarity) ||
                    similarity < faceThreshold) {

                return error(
                        HttpStatus.FORBIDDEN,
                        "Face verification failed. Please ensure good lighting and use your registered face."
                );
            }

            // 11. Verify passive image-based liveness
            float[] liveScores;
            try {
                liveScores = faceVerificationService.checkLiveness(imageBytes);
            } catch (IllegalArgumentException e) {
                return error(HttpStatus.BAD_REQUEST, e.getMessage());
            } catch (Exception e) {
                log.error("Face liveness service unavailable: {}", e.getMessage());
                return error(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Liveness verification service is temporarily unavailable."
                );
            }

            if (liveScores == null ||
                    liveScores.length != 3 ||
                    !Float.isFinite(liveScores[0]) ||
                    !Float.isFinite(liveScores[1]) ||
                    !Float.isFinite(liveScores[2])) {

                return error(
                        HttpStatus.FORBIDDEN,
                        "Liveness verification failed."
                );
            }

            float liveScore = liveScores[FaceLivenessService.LIVE_CLASS];

            if (liveScore < liveThreshold ||
                    liveScore <= liveScores[FaceLivenessService.PRINT_ATTACK_CLASS] ||
                    liveScore <= liveScores[FaceLivenessService.REPLAY_ATTACK_CLASS]) {

                return error(
                        HttpStatus.FORBIDDEN,
                        "Live face verification failed. Please capture your real face directly in front of the camera."
                );
            }

            // 11b. Optional multi-frame active landmark liveness challenge
            String livenessMode = "PASSIVE_MINIFASNET";
            boolean challengeVerified = false;
            if (challengeImage != null && !challengeImage.isEmpty()) {
                if (challengeImage.getSize() > 5 * 1024 * 1024) {
                    return error(HttpStatus.BAD_REQUEST, "Challenge image must not exceed 5 MB.");
                }
                try {
                    faceVerificationService.verifyActiveMotionChallenge(
                            student, imageBytes, challengeImage.getBytes(), challengeType, faceThreshold, liveThreshold);
                    livenessMode = "ACTIVE_MULTI_FRAME";
                    challengeVerified = true;
                } catch (IllegalArgumentException e) {
                    return error(HttpStatus.BAD_REQUEST, e.getMessage());
                } catch (IllegalStateException e) {
                    return error(HttpStatus.FORBIDDEN, e.getMessage());
                } catch (Exception e) {
                    log.error("Active liveness verification failed: {}", e.getMessage());
                    return error(HttpStatus.SERVICE_UNAVAILABLE,
                            "Active liveness verification service is temporarily unavailable.");
                }
            }

            // 12. Check duplicate attendance
            if (attendanceService.hasMarkedAttendanceToday(student, subject)) {
                return error(
                        HttpStatus.CONFLICT,
                        "Attendance is already marked for this subject today."
                );
            }

            // 12b. Evaluate AI GPS/biometric anomaly flags
            boolean anomalyFlag = false;
            String anomalyReason = null;
            if (attendanceAuditService != null) {
                AttendanceAuditService.AuditResult audit = attendanceAuditService.evaluateCheckIn(
                        student, subject, token, latitude, longitude,
                        similarity, faceThreshold, liveScore, liveThreshold,
                        attendanceService.findBySubject(subject));
                anomalyFlag = audit.isAnomalyFlag();
                anomalyReason = audit.getAnomalyReason();
            }

            // 13. Mark attendance (protected by DB unique constraint against concurrent requests)
            Attendance savedAttendance;
            try {
                savedAttendance = attendanceService.markAttendance(
                        student,
                        subject,
                        latitude,
                        longitude,
                        locationAddress,
                        token,
                        Math.round(similarity * 1000.0) / 1000.0,
                        Math.round(liveScore * 1000.0) / 1000.0,
                        Math.round(distance * 10.0) / 10.0,
                        livenessMode,
                        anomalyFlag,
                        anomalyReason
                );
            } catch (DataIntegrityViolationException | IllegalStateException dupEx) {
                return error(
                        HttpStatus.CONFLICT,
                        "Attendance is already marked for this subject today."
                );
            }

            Map<String, Object> okBody = new LinkedHashMap<>();
            okBody.put("success", true);
            okBody.put("status", savedAttendance.getStatus());
            okBody.put("attendanceId", savedAttendance.getId());
            okBody.put("livenessMode", livenessMode);
            okBody.put("livenessChallengeVerified", challengeVerified);
            okBody.put("message", "Attendance marked successfully.");
            return ResponseEntity.ok(okBody);

        } catch (Exception e) {
            log.error("Unexpected error during markAttendanceQr", e);
            return error(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to mark attendance. Please try again."
            );
        }
    }

    private boolean countsAsPresent(String status) {
        if ("PRESENT".equalsIgnoreCase(status)) return true;
        return lateCountsAsPresent && "LATE".equalsIgnoreCase(status);
    }

    private String resolveAttendanceStatus(double percentage, long totalClasses) {
        if (totalClasses == 0) return "No Sessions";
        if (percentage >= 75.0) return "Good";
        if (percentage >= 60.0) return "Warning";
        return "Low";
    }

    private LocalDate parseDateInIST(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDateTime.parse(value.trim()).toLocalDate();
        } catch (Exception ignored) {}
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception ignored) {}
        try {
            return Instant.parse(value.trim()).atZone(IST).toLocalDate();
        } catch (Exception ignored) {}
        try {
            return OffsetDateTime.parse(value.trim()).atZoneSameInstant(IST).toLocalDate();
        } catch (Exception ignored) {}
        return null;
    }

    // Compare class and division
    private boolean same(String first, String second) {
        return first != null &&
                second != null &&
                first.trim().equalsIgnoreCase(second.trim());
    }

    // Validate GPS coordinates
    private boolean validCoordinates(
            Double latitude,
            Double longitude) {

        return latitude != null &&
                longitude != null &&
                Double.isFinite(latitude) &&
                Double.isFinite(longitude) &&
                latitude >= -90 &&
                latitude <= 90 &&
                longitude >= -180 &&
                longitude <= 180;
    }

    // Calculate distance using Haversine formula
    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        double earthRadius = 6371000.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) *
                Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return earthRadius * c;
    }

    // Common error response
    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status).body(
                Map.of(
                        "success", false,
                        "error", message,
                        "message", message
                )
        );
    }
}
