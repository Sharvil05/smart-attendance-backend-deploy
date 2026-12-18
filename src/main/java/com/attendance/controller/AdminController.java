//package com.attendance.controller;
//
//import com.attendance.entity.Attendance;
//import com.attendance.entity.AttendanceToken;
//import com.attendance.entity.ClassEntity;
//import com.attendance.entity.Subject;
//import com.attendance.entity.User;
//import com.attendance.service.AttendanceService;
//import com.attendance.service.ClassService;
//import com.attendance.service.EmailService;
//import com.attendance.service.FirebaseAttendanceTokenService;
//import com.attendance.service.SubjectService;
//import com.attendance.service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import java.util.List;
//
//import java.time.Instant;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.Month;
//import java.time.OffsetDateTime;
//import java.time.ZoneId;
//import java.time.format.TextStyle;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/api/admin")
//public class AdminController {
//
//    @Autowired
//    private UserService userService;
//
//    @Autowired
//    private SubjectService subjectService;
//
//    @Autowired
//    private ClassService classService;
//
//    @Autowired
//    private EmailService emailService;
//
//    @Autowired
//    private AttendanceService attendanceService;
//
//    @Autowired
//    private FirebaseAttendanceTokenService firebaseAttendanceTokenService;
//
//    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
//
//    // ============================================================
//    // ADMIN DASHBOARD
//    // ============================================================
//
//    @GetMapping("/dashboard")
//    public ResponseEntity<?> dashboard() {
//        Map<String, Object> response = new HashMap<>();
//        response.put("teachers", userService.findAllTeachers());
//        response.put("students", userService.findApprovedStudents());
//        response.put("pendingStudents", userService.findPendingStudents());
//        response.put("classes", classService.findAllClasses());
//        response.put("subjects", subjectService.findAllSubjects());
//        return ResponseEntity.ok(response);
//    }
//
//    @GetMapping("/teachers")
//    public ResponseEntity<List<User>> getAllTeachers() {
//        return ResponseEntity.ok(userService.findAllTeachers());
//    }
//
//    // ============================================================
//    // ADD TEACHER
//    // ============================================================
//
//    @PostMapping("/add-teacher")
//    public ResponseEntity<?> addTeacher(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String username = payload.get("username");
//            String password = payload.get("password");
//            String email = payload.get("email");
//            String fullName = payload.get("fullName");
//
//            if (userService.existsByUsername(username)) {
//                response.put("error", "Username already exists");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//            if (userService.existsByEmail(email)) {
//                response.put("error", "Email already exists");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//            User teacher = new User();
//            teacher.setUsername(username);
//            teacher.setPassword(password);
//            teacher.setEmail(email);
//            teacher.setFullName(fullName);
//            teacher.setRoleId(1);
//            teacher.setIsApproved(true);
//
//            userService.saveUser(teacher);
//
//            emailService.sendTeacherCredentials(email, username, password, fullName);
//
//            response.put("message", "Teacher added successfully! Login credentials have been sent to " + email);
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            response.put("error", "Failed to add teacher: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // ADD CLASS
//    // ============================================================
//
//    @PostMapping("/add-class")
//    public ResponseEntity<?> addClass(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String className = payload.get("className");
//            String classCode = payload.get("classCode");
//            String description = payload.get("description");
//
//            if (classService.existsByClassCode(classCode)) {
//                response.put("error", "Class code already exists");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//            classService.createClass(className, classCode, description);
//            response.put("message", "Class added successfully!");
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            response.put("error", "Failed to add class: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // ADD SUBJECT (ADMIN)
//    // ============================================================
//
//    @PostMapping("/add-subject")
//    public ResponseEntity<?> addSubject(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String subjectName = payload.get("subjectName");
//            String subjectCode = payload.get("subjectCode");
//            String description = payload.get("description");
//            String teacherId = payload.get("teacherId");
//
//            if (subjectService.findBySubjectCode(subjectCode).isPresent()) {
//                response.put("error", "Subject code already exists");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//            Subject subject = new Subject();
//            subject.setSubjectName(subjectName);
//            subject.setSubjectCode(subjectCode);
//            subject.setDescription(description);
//            subject.setTeacherId(teacherId);
//            subjectService.saveSubject(subject);
//
//            response.put("message", "Subject added successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to add subject: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // MASTER ACCESS
//    // ============================================================
//
//    @GetMapping("/master-access")
//    public ResponseEntity<?> masterAccessList() {
//        List<User> allUsers = new ArrayList<>();
//        List<User> teachers = userService.findAllTeachers();
//        List<User> approved = userService.findApprovedStudents();
//        List<User> pending = userService.findPendingStudents();
//        if (teachers != null) allUsers.addAll(teachers);
//        if (approved != null) allUsers.addAll(approved);
//        if (pending != null) allUsers.addAll(pending);
//
//        List<Object> result = new ArrayList<>();
//        for (User u : allUsers) {
//            Map<String, Object> row = new HashMap<>();
//            row.put("id", u.getId());
//            row.put("fullName", u.getFullName());
//            row.put("username", u.getUsername());
//            row.put("email", u.getEmail());
//            row.put("role", u.isAdmin() ? "ADMIN" : u.isTeacher() ? "TEACHER" : "STUDENT");
//            row.put("approved", Boolean.TRUE.equals(u.getIsApproved()));
//            result.add(row);
//        }
//        return ResponseEntity.ok(result);
//    }
//
//    @PostMapping("/master-access/{action}")
//    public ResponseEntity<?> masterAccessToggle(
//            @PathVariable String action,
//            @RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        String id = payload.get("id");
//        Optional<User> userOpt = userService.findById(id);
//        if (userOpt.isEmpty()) {
//            response.put("error", "User not found");
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//        }
//
//        User user = userOpt.get();
//        boolean grant = "approve".equalsIgnoreCase(action);
//        user.setIsApproved(grant);
//        userService.updateUser(user);
//
//        response.put("message", (grant ? "Access granted for " : "Access revoked for ") + user.getFullName());
//        return ResponseEntity.ok(response);
//    }
//
//    // ============================================================
//    // UPDATE / DELETE TEACHER
//    // ============================================================
//
//    @PostMapping("/update-teacher")
//    public ResponseEntity<?> updateTeacher(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String id = payload.get("id");
//            String fullName = payload.get("fullName");
//            String username = payload.get("username");
//            String email = payload.get("email");
//
//            Optional<User> userOpt = userService.findById(id);
//            if (userOpt.isPresent()) {
//                User user = userOpt.get();
//
//                if (!user.getUsername().equals(username) && userService.existsByUsername(username)) {
//                    response.put("error", "Username already exists");
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//                }
//
//                if (!user.getEmail().equals(email) && userService.existsByEmail(email)) {
//                    response.put("error", "Email already exists");
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//                }
//
//                user.setFullName(fullName);
//                user.setUsername(username);
//                user.setEmail(email);
//                userService.updateUser(user);
//
//                response.put("message", "Teacher updated successfully!");
//                return ResponseEntity.ok(response);
//            } else {
//                response.put("error", "Teacher not found");
//                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//            }
//        } catch (Exception e) {
//            response.put("error", "Failed to update teacher: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    @PostMapping("/delete-teacher")
//    public ResponseEntity<?> deleteTeacher(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            userService.deleteUser(payload.get("id"));
//            response.put("message", "Teacher deleted successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to delete teacher: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // UPDATE / DELETE STUDENT
//    // ============================================================
//
//    @PostMapping("/update-student")
//    public ResponseEntity<?> updateStudent(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String id = payload.get("id");
//            String fullName = payload.get("fullName");
//            String username = payload.get("username");
//            String email = payload.get("email");
//
//            Optional<User> userOpt = userService.findById(id);
//            if (userOpt.isPresent()) {
//                User user = userOpt.get();
//
//                if (!user.getUsername().equals(username) && userService.existsByUsername(username)) {
//                    response.put("error", "Username already exists");
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//                }
//
//                if (!user.getEmail().equals(email) && userService.existsByEmail(email)) {
//                    response.put("error", "Email already exists");
//                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//                }
//
//                user.setFullName(fullName);
//                user.setUsername(username);
//                user.setEmail(email);
//                userService.updateUser(user);
//
//                response.put("message", "Student updated successfully!");
//                return ResponseEntity.ok(response);
//            } else {
//                response.put("error", "Student not found");
//                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//            }
//        } catch (Exception e) {
//            response.put("error", "Failed to update student: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    @PostMapping("/delete-student")
//    public ResponseEntity<?> deleteStudent(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            userService.deleteUser(payload.get("id"));
//            response.put("message", "Student deleted successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to delete student: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // UPDATE / DELETE CLASS
//    // ============================================================
//
//    @PostMapping("/update-class")
//    public ResponseEntity<?> updateClass(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String id = payload.get("id");
//            String className = payload.get("className");
//            String classCode = payload.get("classCode");
//            String description = payload.get("description");
//
//            Optional<ClassEntity> classOpt = classService.findByClassCode(classCode);
//            if (classOpt.isPresent() && !classOpt.get().getId().equals(id)) {
//                response.put("error", "Class code already exists");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//            ClassEntity classEntity = new ClassEntity();
//            classEntity.setId(id);
//            classEntity.setClassName(className);
//            classEntity.setClassCode(classCode);
//            classEntity.setDescription(description);
//            classService.saveClass(classEntity);
//
//            response.put("message", "Class updated successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to update class: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    @PostMapping("/delete-class")
//    public ResponseEntity<?> deleteClass(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            classService.deleteClass(payload.get("id"));
//            response.put("message", "Class deleted successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to delete class: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // UPDATE / DELETE SUBJECT
//    // ============================================================
//
//    @PostMapping("/update-subject")
//    public ResponseEntity<?> updateSubject(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            String id = payload.get("id");
//            String subjectName = payload.get("subjectName");
//            String subjectCode = payload.get("subjectCode");
//            String description = payload.get("description");
//
//            Optional<Subject> subjectOpt = subjectService.findBySubjectCode(subjectCode);
//            if (subjectOpt.isPresent() && !subjectOpt.get().getId().equals(id)) {
//                response.put("error", "Subject code already exists");
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//            }
//
//            Optional<Subject> existingOpt = subjectService.findById(id);
//            if (existingOpt.isPresent()) {
//                Subject subject = existingOpt.get();
//                subject.setSubjectName(subjectName);
//                subject.setSubjectCode(subjectCode);
//                subject.setDescription(description);
//                subjectService.saveSubject(subject);
//
//                response.put("message", "Subject updated successfully!");
//                return ResponseEntity.ok(response);
//            } else {
//                response.put("error", "Subject not found");
//                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
//            }
//        } catch (Exception e) {
//            response.put("error", "Failed to update subject: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    @PostMapping("/delete-subject")
//    public ResponseEntity<?> deleteSubject(@RequestBody Map<String, String> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            subjectService.deleteSubject(payload.get("id"));
//            response.put("message", "Subject deleted successfully!");
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            response.put("error", "Failed to delete subject: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // SEND MONTHLY ATTENDANCE REPORT
//    // ============================================================
//
//    @PostMapping("/send-monthly-report")
//    public ResponseEntity<?> sendMonthlyReport(@RequestBody Map<String, Integer> payload) {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            int month = payload.get("month");
//            int year = payload.get("year");
//
//            List<User> students = userService.findApprovedStudents();
//            List<Attendance> allAttendance = attendanceService.findAll();
//            List<Subject> allSubjects = subjectService.findAllSubjects();
//            List<AttendanceToken> allTokens = firebaseAttendanceTokenService.findAll();
//
//            Map<String, Subject> subjectMap = allSubjects.stream()
//                    .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
//
//            Map<String, List<String>> classDatesPerSubject = new LinkedHashMap<>();
//            for (AttendanceToken token : allTokens) {
//                if (token.getSubjectId() == null || token.getCreatedAt() == null) continue;
//                LocalDate tokenDate = parseDateInIST(token.getCreatedAt());
//                if (tokenDate == null || tokenDate.getMonthValue() != month || tokenDate.getYear() != year) continue;
//                classDatesPerSubject.computeIfAbsent(token.getSubjectId(), k -> new ArrayList<>()).add(tokenDate.toString());
//            }
//
//            classDatesPerSubject.replaceAll((subjectId, dates) ->
//                    dates.stream().distinct().sorted().collect(Collectors.toList())
//            );
//
//            List<Attendance> monthlyAttendance = allAttendance.stream()
//                    .filter(a -> {
//                        if (a.getAttendanceDate() == null) return false;
//                        LocalDate attendanceDate = parseDateInIST(a.getAttendanceDate());
//                        return attendanceDate != null
//                                && attendanceDate.getMonthValue() == month
//                                && attendanceDate.getYear() == year;
//                    })
//                    .collect(Collectors.toList());
//
//            Map<String, Set<String>> studentEnrolledSubjects = new LinkedHashMap<>();
//            for (Attendance attendance : allAttendance) {
//                if (attendance.getStudentId() == null || attendance.getSubjectId() == null) continue;
//                studentEnrolledSubjects
//                        .computeIfAbsent(attendance.getStudentId(), k -> new LinkedHashSet<>())
//                        .add(attendance.getSubjectId());
//            }
//
//            String monthYear = Month.of(month).getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + year;
//            int sent = 0;
//            int failed = 0;
//
//            for (User student : students) {
//                if (student.getEmail() == null || student.getEmail().isBlank()) continue;
//
//                Set<String> enrolledSubjectIds = studentEnrolledSubjects.getOrDefault(student.getId(), new LinkedHashSet<>());
//                Set<String> reportSubjectIds = new LinkedHashSet<>(classDatesPerSubject.keySet());
//
//                if (!enrolledSubjectIds.isEmpty()) {
//                    reportSubjectIds.retainAll(enrolledSubjectIds);
//                }
//                if (reportSubjectIds.isEmpty() && !classDatesPerSubject.isEmpty()) {
//                    reportSubjectIds = new LinkedHashSet<>(classDatesPerSubject.keySet());
//                }
//                if (reportSubjectIds.isEmpty()) continue;
//
//                Map<String, Set<String>> studentPresentDates = new LinkedHashMap<>();
//                for (Attendance attendance : monthlyAttendance) {
//                    if (!student.getId().equals(attendance.getStudentId())) continue;
//                    if (!"PRESENT".equalsIgnoreCase(attendance.getStatus())) continue;
//                    if (attendance.getSubjectId() == null) continue;
//
//                    LocalDate presentDate = parseDateInIST(attendance.getAttendanceDate());
//                    if (presentDate == null) continue;
//
//                    studentPresentDates
//                            .computeIfAbsent(attendance.getSubjectId(), k -> new LinkedHashSet<>())
//                            .add(presentDate.toString());
//                }
//
//                List< Map<String, String> > rows = new ArrayList<>();
//                for (String subjectId : reportSubjectIds) {
//                    Subject subject = subjectMap.get(subjectId);
//                    if (subject == null) continue;
//
//                    List<String> classDates = classDatesPerSubject.getOrDefault(subjectId, new ArrayList<>());
//                    if (classDates.isEmpty()) continue;
//
//                    Set<String> presentDates = studentPresentDates.getOrDefault(subjectId, new LinkedHashSet<>());
//                    long total = classDates.size();
//                    long present = presentDates.stream().filter(classDates::contains).count();
//                    long absent = total - present;
//                    double percentage = total > 0 ? (present * 100.0 / total) : 0;
//
//                    String dayWise = classDates.stream()
//                            .map(date -> date + ":" + (presentDates.contains(date) ? "PRESENT" : "ABSENT"))
//                            .collect(Collectors.joining(","));
//
//                    Map<String, String> row = new LinkedHashMap<>();
//                    row.put("subject", subject.getSubjectName() + " (" + subject.getSubjectCode() + ")");
//                    row.put("total", String.valueOf(total));
//                    row.put("present", String.valueOf(present));
//                    row.put("absent", String.valueOf(absent));
//                    row.put("percent", String.valueOf(percentage));
//                    row.put("dayWise", dayWise);
//                    rows.add(row);
//                }
//
//                if (rows.isEmpty()) continue;
//
//                List<String> recipients = new ArrayList<>();
//                recipients.add(student.getEmail());
//                if (student.getParentEmail() != null && !student.getParentEmail().isBlank()) {
//                    recipients.add(student.getParentEmail());
//                }
//
//                boolean success = emailService.sendMonthlyAttendanceReport(
//                        recipients, student.getFullName(), monthYear, rows
//                );
//                if (success) sent++;
//                else failed++;
//            }
//
//            String msg = "Monthly report sent to " + sent + " student(s).";
//            if (failed > 0) msg += " " + failed + " failed.";
//
//            response.put("message", msg);
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            response.put("error", "Failed to send reports: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    // ============================================================
//    // SEND OVERALL ATTENDANCE REPORT
//    // ============================================================
//
//    @PostMapping("/send-overall-report")
//    public ResponseEntity<?> sendOverallReport() {
//        Map<String, Object> response = new HashMap<>();
//        try {
//            List<User> students = userService.findApprovedStudents();
//            List<Attendance> allAttendance = attendanceService.findAll();
//            List<Subject> allSubjects = subjectService.findAllSubjects();
//            List<AttendanceToken> allTokens = firebaseAttendanceTokenService.findAll();
//
//            Map<String, Subject> subjectMap = allSubjects.stream()
//                    .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
//
//            Map<String, List<String>> allClassDatesPerSubject = new LinkedHashMap<>();
//            for (AttendanceToken token : allTokens) {
//                if (token.getSubjectId() == null || token.getCreatedAt() == null) continue;
//                LocalDate tokenDate = parseDateInIST(token.getCreatedAt());
//                if (tokenDate == null) continue;
//                allClassDatesPerSubject.computeIfAbsent(token.getSubjectId(), k -> new ArrayList<>()).add(tokenDate.toString());
//            }
//
//            allClassDatesPerSubject.replaceAll((subjectId, dates) ->
//                    dates.stream().distinct().sorted().collect(Collectors.toList())
//            );
//
//            Map<String, Set<String>> studentEnrolledSubjects = new LinkedHashMap<>();
//            for (Attendance attendance : allAttendance) {
//                if (attendance.getStudentId() == null || attendance.getSubjectId() == null) continue;
//                studentEnrolledSubjects
//                        .computeIfAbsent(attendance.getStudentId(), k -> new LinkedHashSet<>())
//                        .add(attendance.getSubjectId());
//            }
//
//            int sent = 0;
//            int failed = 0;
//
//            for (User student : students) {
//                if (student.getEmail() == null || student.getEmail().isBlank()) continue;
//
//                Set<String> enrolledSubjectIds = studentEnrolledSubjects.getOrDefault(student.getId(), new LinkedHashSet<>());
//                Set<String> reportSubjectIds = new LinkedHashSet<>(allClassDatesPerSubject.keySet());
//
//                if (!enrolledSubjectIds.isEmpty()) {
//                    reportSubjectIds.retainAll(enrolledSubjectIds);
//                }
//                if (reportSubjectIds.isEmpty()) continue;
//
//                Map<String, Set<String>> studentPresentDates = new LinkedHashMap<>();
//                for (Attendance attendance : allAttendance) {
//                    if (!student.getId().equals(attendance.getStudentId())) continue;
//                    if (!"PRESENT".equalsIgnoreCase(attendance.getStatus())) continue;
//                    if (attendance.getSubjectId() == null) continue;
//
//                    LocalDate presentDate = parseDateInIST(attendance.getAttendanceDate());
//                    if (presentDate == null) continue;
//
//                    studentPresentDates
//                            .computeIfAbsent(attendance.getSubjectId(), k -> new LinkedHashSet<>())
//                            .add(presentDate.toString());
//                }
//
//                List< Map<String, String> > rows = new ArrayList<>();
//                for (String subjectId : reportSubjectIds) {
//                    Subject subject = subjectMap.get(subjectId);
//                    if (subject == null) continue;
//
//                    List<String> classDates = allClassDatesPerSubject.getOrDefault(subjectId, new ArrayList<>());
//                    if (classDates.isEmpty()) continue;
//
//                    Set<String> presentDates = studentPresentDates.getOrDefault(subjectId, new LinkedHashSet<>());
//                    long total = classDates.size();
//                    long present = presentDates.stream().filter(classDates::contains).count();
//                    long absent = total - present;
//                    double percentage = total > 0 ? (present * 100.0 / total) : 0;
//
//                    String dayWise = classDates.stream()
//                            .map(date -> date + ":" + (presentDates.contains(date) ? "PRESENT" : "ABSENT"))
//                            .collect(Collectors.joining(","));
//
//                    Map<String, String> row = new LinkedHashMap<>();
//                    row.put("subject", subject.getSubjectName() + " (" + subject.getSubjectCode() + ")");
//                    row.put("total", String.valueOf(total));
//                    row.put("present", String.valueOf(present));
//                    row.put("absent", String.valueOf(absent));
//                    row.put("percent", String.valueOf(percentage));
//                    row.put("dayWise", dayWise);
//                    rows.add(row);
//                }
//
//                if (rows.isEmpty()) continue;
//
//                List<String> recipients = new ArrayList<>();
//                recipients.add(student.getEmail());
//                if (student.getParentEmail() != null && !student.getParentEmail().isBlank()) {
//                    recipients.add(student.getParentEmail());
//                }
//
//                boolean success = emailService.sendMonthlyAttendanceReport(
//                        recipients, student.getFullName(), "Overall (All Time)", rows
//                );
//                if (success) sent++;
//                else failed++;
//            }
//
//            String msg = "Overall report sent to " + sent + " student(s).";
//            if (failed > 0) msg += " " + failed + " failed.";
//
//            response.put("message", msg);
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            response.put("error", "Failed to send overall reports: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
//        }
//    }
//
//    private LocalDate parseDateInIST(String value) {
//        if (value == null || value.isBlank()) return null;
//        try {
//            return LocalDateTime.parse(value).toLocalDate();
//        } catch (Exception ignored) {
//        }
//        try {
//            return Instant.parse(value).atZone(IST).toLocalDate();
//        } catch (Exception ignored) {
//        }
//        try {
//            return OffsetDateTime.parse(value).atZoneSameInstant(IST).toLocalDate();
//        } catch (Exception ignored) {
//        }
//        return null;
//    }
//}

package com.attendance.controller;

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
import com.attendance.service.ClassService;
import com.attendance.service.EmailService;
import com.attendance.service.GeminiAiService;
import com.attendance.service.JpaAttendanceTokenRepositoryService;
import com.attendance.service.MonthlyReportService;
import com.attendance.service.StudentClassHistoryService;
import com.attendance.service.SubjectService;
import com.attendance.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import com.attendance.service.SubjectAssignmentService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private SubjectService subjectService;

    @Autowired
    private ClassService classService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

    @Autowired
    private SubjectAssignmentService subjectAssignmentService;

    @Autowired
    private StudentClassHistoryService studentClassHistoryService;

    @Autowired
    private MonthlyReportService monthlyReportService;

    @Autowired(required = false)
    private AttendanceInsightsService attendanceInsightsService;

    @Autowired(required = false)
    private AttendanceAuditService attendanceAuditService;

    @Autowired(required = false)
    private GeminiAiService geminiAiService;

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    // ============================================================
    // ADMIN DASHBOARD
    // ============================================================

    @GetMapping("/dashboard")
    public ResponseEntity<?> dashboard() {

        List<ClassEntity> allClasses = classService.findAllClasses();
        List<Subject> allSubjects = subjectService.findAllSubjects();
        List<User> allTeachers = userService.findAllTeachers();
        List<User> approvedStudents = userService.findApprovedStudents();
        List<User> pendingStudents = userService.findPendingStudents();
        List<SubjectAssignment> allAssignments = subjectAssignmentService.findAll();

        Map<String, ClassEntity> classMap = allClasses.stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));
        Map<String, Subject> subjectMap = allSubjects.stream()
                .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
        Map<String, User> teacherMap = allTeachers.stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        Map<String, Object> response = new HashMap<>();

        response.put("teachers",
                allTeachers.stream()
                        .map(u -> toAdminUserResponse(u, classMap))
                        .collect(Collectors.toList()));

        response.put("students",
                approvedStudents.stream()
                        .map(u -> toAdminUserResponse(u, classMap))
                        .collect(Collectors.toList()));

        response.put("pendingStudents",
                pendingStudents.stream()
                        .map(u -> toAdminUserResponse(u, classMap))
                        .collect(Collectors.toList()));

        response.put("classes", allClasses);
        response.put("subjects", allSubjects);
        response.put("subjectAssignments", buildEnrichedAssignments(allAssignments, subjectMap, teacherMap, classMap));

        List<Attendance> allAttendance = attendanceService.findAll();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalTeachers", allTeachers.size());
        stats.put("approvedStudents", approvedStudents.size());
        stats.put("pendingStudents", pendingStudents.size());
        stats.put("totalClasses", allClasses.size());
        stats.put("totalSubjects", allSubjects.size());
        stats.put("totalAssignments", allAssignments.size());
        stats.put("totalAttendanceRecords", allAttendance.size());

        List<Map<String, Object>> anomalies = List.of();
        if (attendanceAuditService != null) {
            Map<String, User> stuMap = approvedStudents.stream()
                    .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
            anomalies = attendanceAuditService.buildAnomalyFeed(allAttendance, stuMap, subjectMap, classMap);
        }
        stats.put("flaggedAnomalies", anomalies.size());

        List<Map<String, Object>> atRiskStudents = List.of();
        if (attendanceInsightsService != null) {
            Map<String, StudentClassHistory> currentHistMap = new HashMap<>();
            for (User stu : approvedStudents) {
                studentClassHistoryService.getCurrentAssignment(stu.getId())
                        .ifPresent(h -> currentHistMap.put(stu.getId(), h));
            }
            atRiskStudents = attendanceInsightsService.computeAtRiskStudentsForAssignments(
                    allAssignments, approvedStudents, currentHistMap, subjectMap,
                    attendanceTokenRepositoryService.findAll(), allAttendance);
        }
        stats.put("atRiskStudentsCount", atRiskStudents.size());

        response.put("stats", stats);
        response.put("anomalies", anomalies);
        response.put("atRiskStudents", atRiskStudents);
        response.put("geminiConfigured", geminiAiService != null && geminiAiService.isGeminiConfigured());

        return ResponseEntity.ok(response);
    }

    private List<Map<String, Object>> buildEnrichedAssignments(
            List<SubjectAssignment> assignments,
            Map<String, Subject> subjectMap,
            Map<String, User> teacherMap,
            Map<String, ClassEntity> classMap) {

        List<Map<String, Object>> list = new ArrayList<>();
        for (SubjectAssignment a : assignments) {
            Subject subj = subjectMap.get(a.getSubjectId());
            User teacher = teacherMap.get(a.getTeacherId());
            ClassEntity cls = classMap.get(a.getClassId());

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", a.getId());
            row.put("subjectId", a.getSubjectId());
            row.put("subjectName", subj != null ? subj.getSubjectName() : "Unknown");
            row.put("subjectCode", subj != null ? subj.getSubjectCode() : null);
            row.put("teacherId", a.getTeacherId());
            row.put("teacherName", teacher != null ? teacher.getFullName() : "Unknown");
            row.put("teacherUsername", teacher != null ? teacher.getUsername() : null);
            row.put("classId", a.getClassId());
            row.put("className", cls != null ? cls.getClassName() : "Unknown");
            row.put("classCode", cls != null ? cls.getClassCode() : null);
            row.put("division", a.getDivision());
            list.add(row);
        }
        return list;
    }

    private Map<String, Object> toAdminUserResponse(User user, Map<String, ClassEntity> classMap) {

        Map<String, Object> data = new HashMap<>();

        data.put("id", user.getId());
        data.put("fullName", user.getFullName());
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("roleId", user.getRoleId());
        data.put("isApproved", user.getIsApproved());

        if (user.isStudent()) {
            ClassEntity cls = user.getClassId() != null ? classMap.get(user.getClassId()) : null;
            data.put("zprn", user.getZprn());
            data.put("parentEmail", user.getParentEmail());
            data.put("department", user.getDepartment());
            data.put("admissionAcademicYear", user.getAdmissionAcademicYear());
            data.put("requestedStudyYear", user.getRequestedStudyYear());
            data.put("requestedDivision", user.getRequestedDivision());
            data.put("classId", user.getClassId());
            data.put("className", cls != null ? cls.getClassName() : null);
            data.put("classCode", cls != null ? cls.getClassCode() : null);
            data.put("assignedDivision", user.getAssignedDivision());
        }

        return data;
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<Map<String, Object>>> getAllTeachers() {
        Map<String, ClassEntity> emptyMap = Collections.emptyMap();
        return ResponseEntity.ok(userService.findAllTeachers().stream()
                .map(t -> toAdminUserResponse(t, emptyMap))
                .collect(Collectors.toList()));
    }

    // ============================================================
    // ADD TEACHER
    // ============================================================

    @PostMapping("/add-teacher")
    public ResponseEntity<?> addTeacher(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String username = payload.get("username") != null ? payload.get("username").trim() : null;
            String password = payload.get("password");
            String email = payload.get("email") != null ? payload.get("email").trim() : null;
            String fullName = payload.get("fullName") != null ? payload.get("fullName").trim() : null;

            if (username == null || username.isBlank()
                    || password == null || password.length() < 6
                    || email == null || email.isBlank()
                    || fullName == null || fullName.isBlank()) {
                response.put("error", "Full name, username, email and a password (min 6 chars) are required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (userService.existsByUsername(username)) {
                response.put("error", "Username already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }

            if (userService.existsByEmail(email)) {
                response.put("error", "Email already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }

            User teacher = new User();
            teacher.setUsername(username);
            teacher.setPassword(password);
            teacher.setEmail(email);
            teacher.setFullName(fullName);
            teacher.setRoleId(1);
            teacher.setIsApproved(true);

            User saved = userService.saveUser(teacher);

            emailService.sendTeacherCredentials(email, username, password, fullName);

            response.put("message", "Teacher added successfully! Login credentials have been sent to " + email);
            response.put("id", saved.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            response.put("error", "Failed to add teacher");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============================================================
    // ADD CLASS
    // ============================================================

    @PostMapping("/add-class")
    public ResponseEntity<?> addClass(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String className = payload.get("className");
            String classCode = payload.get("classCode");
            String description = payload.get("description");

            ClassEntity created = classService.createClass(className, classCode, description);
            response.put("message", "Class added successfully!");
            response.put("classEntity", created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Invalid class details";
            HttpStatus status = msg.toLowerCase().contains("already exists")
                    ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
            response.put("error", msg);
            return ResponseEntity.status(status).body(response);
        } catch (Exception e) {
            response.put("error", "Failed to add class");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============================================================
    // ADD SUBJECT (ADMIN)
    // ============================================================

    @PostMapping("/add-subject")
    @Transactional
    public ResponseEntity<?> addSubject(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String selectedSubjectId = payload.get("selectedSubjectId");
            String subjectName = payload.get("subjectName") != null ? payload.get("subjectName").trim() : null;
            String subjectCode = payload.get("subjectCode") != null ? payload.get("subjectCode").trim().toUpperCase() : null;
            String description = payload.get("description") != null ? payload.get("description").trim() : null;
            String teacherId = payload.get("teacherId");
            String classId = payload.get("classId");
            String division = payload.get("division");

            boolean hasFullAssignment = teacherId != null && !teacherId.isBlank()
                    && classId != null && !classId.isBlank()
                    && division != null && !division.isBlank();

            Subject savedSubject;
            boolean reusedExisting = false;

            if (selectedSubjectId != null && !selectedSubjectId.isBlank()) {
                savedSubject = subjectService.findById(selectedSubjectId.trim())
                        .orElseThrow(() -> new IllegalArgumentException("Selected subject not found"));
                reusedExisting = true;
            } else {
                if (subjectName == null || subjectName.isBlank()
                        || subjectCode == null || subjectCode.isBlank()) {
                    response.put("error", "Subject name and subject code are required");
                    return ResponseEntity.badRequest().body(response);
                }

                Optional<Subject> existingOpt = subjectService.findBySubjectCode(subjectCode);
                if (existingOpt.isPresent()) {
                    if (!hasFullAssignment) {
                        response.put("error",
                                "Subject code '" + subjectCode + "' already exists ("
                                        + existingOpt.get().getSubjectName()
                                        + "). Select it from Existing Subjects or choose a different code.");
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                    }
                    savedSubject = existingOpt.get();
                    reusedExisting = true;
                } else {
                    Subject subject = new Subject();
                    subject.setSubjectName(subjectName);
                    subject.setSubjectCode(subjectCode);
                    subject.setDescription(description);
                    if (teacherId != null && !teacherId.isBlank()) {
                        User teacher = userService.findById(teacherId.trim())
                                .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
                        if (!teacher.isTeacher()) {
                            throw new IllegalArgumentException("Selected user is not a teacher");
                        }
                        subject.setTeacherId(teacher.getId());
                    }
                    savedSubject = subjectService.saveSubject(subject);
                }
            }

            if (hasFullAssignment) {
                User teacher = userService.findById(teacherId.trim())
                        .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));
                if (!teacher.isTeacher()) {
                    throw new IllegalArgumentException("Selected user is not a teacher");
                }
                ClassEntity cls = classService.findById(classId.trim())
                        .orElseThrow(() -> new IllegalArgumentException("Class not found"));
                String normDiv = division.trim().toUpperCase();
                if (!normDiv.matches("[A-Z0-9_-]{1,20}")) {
                    throw new IllegalArgumentException("Invalid division. Use letters or numbers.");
                }

                if (subjectAssignmentService.existsAssignment(
                        savedSubject.getId(), teacher.getId(), cls.getId(), normDiv)) {
                    response.put("error", "This subject is already assigned to this teacher, class and division");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }

                SubjectAssignment assignment = new SubjectAssignment();
                assignment.setSubjectId(savedSubject.getId());
                assignment.setTeacherId(teacher.getId());
                assignment.setClassId(cls.getId());
                assignment.setDivision(normDiv);
                subjectAssignmentService.save(assignment);
            } else if (reusedExisting) {
                response.put("error", "Select a teacher, class, and division to assign this existing subject.");
                return ResponseEntity.badRequest().body(response);
            }

            response.put("message", reusedExisting
                    ? "Existing subject assigned successfully!"
                    : "Subject added successfully!");
            response.put("subject", savedSubject);
            return ResponseEntity.status(reusedExisting ? HttpStatus.OK : HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("error", "Failed to add subject");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============================================================
    // MASTER ACCESS
    // ============================================================

    @GetMapping("/master-access")
    public ResponseEntity<?> masterAccessList() {
        List<User> allUsers = new ArrayList<>();
        List<User> teachers = userService.findAllTeachers();
        List<User> approved = userService.findApprovedStudents();
        List<User> pending = userService.findPendingStudents();
        if (teachers != null) allUsers.addAll(teachers);
        if (approved != null) allUsers.addAll(approved);
        if (pending != null) allUsers.addAll(pending);

        List<Object> result = new ArrayList<>();
        for (User u : allUsers) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", u.getId());
            row.put("fullName", u.getFullName());
            row.put("username", u.getUsername());
            row.put("email", u.getEmail());
            row.put("role", u.isAdmin() ? "ADMIN" : u.isTeacher() ? "TEACHER" : "STUDENT");
            row.put("approved", Boolean.TRUE.equals(u.getIsApproved()));
            result.add(row);
        }
        return ResponseEntity.ok(result);
    }


@PostMapping("/master-access/{action}")
public ResponseEntity<?> masterAccessToggle(
        @PathVariable String action,
        @RequestBody Map<String, String> payload) {

    Map<String, Object> response = new HashMap<>();

    if (!"approve".equalsIgnoreCase(action)
            && !"revoke".equalsIgnoreCase(action)) {
        response.put("error", "Invalid action. Use approve or revoke.");
        return ResponseEntity.badRequest().body(response);
    }

    String id = payload.get("id");

    if (id == null || id.isBlank()) {
        response.put("error", "Student ID is required.");
        return ResponseEntity.badRequest().body(response);
    }

    Optional<User> userOpt = userService.findById(id);

    if (userOpt.isEmpty()) {
        response.put("error", "User not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    User user = userOpt.get();

    if (!user.isStudent()) {
        response.put("error", "Only student accounts can be approved or revoked.");
        return ResponseEntity.badRequest().body(response);
    }

    boolean approve = "approve".equalsIgnoreCase(action);

if (approve && (
        user.getClassId() == null || user.getClassId().isBlank()
        || user.getAssignedDivision() == null || user.getAssignedDivision().isBlank()
)) {
    response.put("error",
            "Assign both class and division to the student before approval.");
    return ResponseEntity.badRequest().body(response);
}

    user.setIsApproved(approve);
    userService.updateUser(user);

    response.put("message",
            (approve ? "Student approved: " : "Student access revoked: ")
                    + user.getFullName());

    return ResponseEntity.ok(response);
}


    // ============================================================
    // UPDATE / DELETE TEACHER
    // ============================================================

    @PostMapping("/update-teacher")
    public ResponseEntity<?> updateTeacher(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String id = payload.get("id");
            String fullName = payload.get("fullName");
            String username = payload.get("username");
            String email = payload.get("email");

            Optional<User> userOpt = userService.findById(id);
            if (userOpt.isPresent()) {
                User user = userOpt.get();

                if (!user.getUsername().equals(username) && userService.existsByUsername(username)) {
                    response.put("error", "Username already exists");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }

                if (!user.getEmail().equals(email) && userService.existsByEmail(email)) {
                    response.put("error", "Email already exists");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }

                user.setFullName(fullName);
                user.setUsername(username);
                user.setEmail(email);
                userService.updateUser(user);

                response.put("message", "Teacher updated successfully!");
                return ResponseEntity.ok(response);
            } else {
                response.put("error", "Teacher not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("error", "Failed to update teacher: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/students/{studentId}/reject")
    public ResponseEntity<?> rejectStudent(@PathVariable String studentId) {
        Optional<User> userOpt = userService.findById(studentId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found"));
        }
        User user = userOpt.get();
        if (!user.isStudent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only student accounts can be rejected"));
        }
        user.setIsApproved(false);
        userService.updateUser(user);
        return ResponseEntity.ok(Map.of("message", "Student registration rejected/revoked: " + user.getFullName()));
    }

    @PostMapping("/delete-teacher")
    public ResponseEntity<?> deleteTeacher(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String id = payload.get("id");
            if (id == null || id.isBlank() || userService.findById(id).isEmpty()) {
                response.put("error", "Teacher not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            if (!subjectAssignmentService.findByTeacherId(id).isEmpty()) {
                response.put("error", "Cannot delete teacher with active subject assignments. Remove assignments first.");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            userService.deleteUser(id);
            response.put("message", "Teacher deleted successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Failed to delete teacher");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============================================================
    // UPDATE / DELETE STUDENT
    // ============================================================

    @PostMapping("/update-student")
    public ResponseEntity<?> updateStudent(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String id = payload.get("id");
            String fullName = payload.get("fullName") != null ? payload.get("fullName").trim() : null;
            String username = payload.get("username") != null ? payload.get("username").trim() : null;
            String email = payload.get("email") != null ? payload.get("email").trim() : null;
            String parentEmail = payload.get("parentEmail");
            String zprn = payload.get("zprn");
            String department = payload.get("department");
            String admissionAcademicYear = payload.get("admissionAcademicYear");

            if (id == null || id.isBlank()) {
                response.put("error", "Student ID is required");
                return ResponseEntity.badRequest().body(response);
            }

            Optional<User> userOpt = userService.findById(id);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (!user.isStudent()) {
                    response.put("error", "User is not a student");
                    return ResponseEntity.badRequest().body(response);
                }

                if (username != null && !username.isBlank()
                        && !user.getUsername().equals(username) && userService.existsByUsername(username)) {
                    response.put("error", "Username already exists");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }

                if (email != null && !email.isBlank()
                        && !user.getEmail().equalsIgnoreCase(email) && userService.existsByEmail(email)) {
                    response.put("error", "Email already exists");
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                }

                if (zprn != null && !zprn.isBlank()) {
                    String normalizedZprn = zprn.trim().toUpperCase();
                    if ((user.getZprn() == null || !user.getZprn().equalsIgnoreCase(normalizedZprn))
                            && userService.existsByZprn(normalizedZprn)) {
                        response.put("error", "ZPRN already exists");
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
                    }
                    user.setZprn(normalizedZprn);
                }

                if (fullName != null && !fullName.isBlank()) user.setFullName(fullName);
                if (username != null && !username.isBlank()) user.setUsername(username);
                if (email != null && !email.isBlank()) user.setEmail(email);
                if (parentEmail != null && !parentEmail.isBlank()) user.setParentEmail(parentEmail.trim());
                if (department != null) user.setDepartment(department.trim());
                if (admissionAcademicYear != null) user.setAdmissionAcademicYear(admissionAcademicYear.trim());

                userService.updateUser(user);

                response.put("message", "Student updated successfully!");
                return ResponseEntity.ok(response);
            } else {
                response.put("error", "Student not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("error", "Failed to update student");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/delete-student")
    public ResponseEntity<?> deleteStudent(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String id = payload.get("id");
            if (id == null || id.isBlank() || userService.findById(id).isEmpty()) {
                response.put("error", "Student not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            if (attendanceService.findAll().stream().anyMatch(a -> id.equals(a.getStudentId()))
                    || !studentClassHistoryService.getStudentHistory(id).isEmpty()) {
                response.put("error", "Cannot delete student with existing attendance or class history records. Revoke access instead.");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            userService.deleteUser(id);
            response.put("message", "Student deleted successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Failed to delete student");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


// ============================================================
// ASSIGN CLASS TO STUDENT
// ============================================================

@PostMapping("/assign-student-class")
public ResponseEntity<?> assignStudentClass(
        @RequestBody Map<String, String> payload,
        Authentication authentication) {

    Map<String, Object> response = new HashMap<>();

    try {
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

        LocalDate startDate = (startDateValue == null
                || startDateValue.isBlank())
                ? LocalDate.now(IST)
                : LocalDate.parse(startDateValue);

   User updatedStudent = userService.assignStudentClass(
        studentId,
        classId,
        assignedDivision,
        authentication.getName(),
        startDate
);

        response.put("message", "Class assigned successfully!");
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
        response.put("error", "Failed to assign class");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}


    // ============================================================
    // UPDATE / DELETE CLASS
    // ============================================================

    @PostMapping("/update-class")
    public ResponseEntity<?> updateClass(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String id = payload.get("id");
            String className = payload.get("className");
            String classCode = payload.get("classCode");
            String description = payload.get("description");

            ClassEntity updated = classService.updateClass(id, className, classCode, description);
            response.put("message", "Class updated successfully!");
            response.put("classEntity", updated);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "Invalid class update";
            HttpStatus status = msg.toLowerCase().contains("not found")
                    ? HttpStatus.NOT_FOUND
                    : msg.toLowerCase().contains("already exists")
                    ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
            response.put("error", msg);
            return ResponseEntity.status(status).body(response);
        } catch (Exception e) {
            response.put("error", "Failed to update class");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/delete-class")
    public ResponseEntity<?> deleteClass(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            classService.deleteClass(payload.get("id"));
            response.put("message", "Class deleted successfully!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (IllegalStateException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (Exception e) {
            response.put("error", "Failed to delete class");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============================================================
    // UPDATE / DELETE SUBJECT
    // ============================================================

    @PostMapping("/update-subject")
    public ResponseEntity<?> updateSubject(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            String id = payload.get("id");
            String subjectName = payload.get("subjectName") != null ? payload.get("subjectName").trim() : null;
            String subjectCode = payload.get("subjectCode") != null ? payload.get("subjectCode").trim().toUpperCase() : null;
            String description = payload.get("description") != null ? payload.get("description").trim() : null;

            if (id == null || id.isBlank()
                    || subjectName == null || subjectName.isBlank()
                    || subjectCode == null || subjectCode.isBlank()) {
                response.put("error", "Subject ID, name and code are required");
                return ResponseEntity.badRequest().body(response);
            }

            Optional<Subject> subjectOpt = subjectService.findBySubjectCode(subjectCode);
            if (subjectOpt.isPresent() && !subjectOpt.get().getId().equals(id)) {
                response.put("error", "Subject code already exists");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }

            Optional<Subject> existingOpt = subjectService.findById(id);
            if (existingOpt.isPresent()) {
                Subject subject = existingOpt.get();
                subject.setSubjectName(subjectName);
                subject.setSubjectCode(subjectCode);
                subject.setDescription(description);
                subjectService.saveSubject(subject);

                response.put("message", "Subject updated successfully!");
                return ResponseEntity.ok(response);
            } else {
                response.put("error", "Subject not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("error", "Failed to update subject");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/delete-subject")
    public ResponseEntity<?> deleteSubject(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            subjectService.deleteSubject(payload.get("id"));
            response.put("message", "Subject deleted successfully!");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (IllegalStateException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } catch (Exception e) {
            response.put("error", "Failed to delete subject");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ============================================================
    // CLASS HISTORY, SUBJECT ASSIGNMENTS, ATTENDANCE & REPORTS
    // ============================================================

    @GetMapping("/students/{studentId}/class-history")
    public ResponseEntity<?> getStudentClassHistory(@PathVariable String studentId) {
        Optional<User> studentOpt = userService.findById(studentId);
        if (studentOpt.isEmpty() || !studentOpt.get().isStudent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found"));
        }

        Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

        List<Map<String, Object>> history = studentClassHistoryService.getStudentHistory(studentId).stream()
                .map(h -> {
                    ClassEntity cls = classMap.get(h.getClassId());
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", h.getId());
                    row.put("classId", h.getClassId());
                    row.put("className", cls != null ? cls.getClassName() : "Unknown");
                    row.put("classCode", cls != null ? cls.getClassCode() : null);
                    row.put("assignedDivision", h.getAssignedDivision());
                    row.put("startDate", h.getStartDate());
                    row.put("endDate", h.getEndDate());
                    row.put("current", h.getEndDate() == null);
                    row.put("assignedBy", h.getAssignedBy());
                    row.put("createdAt", h.getCreatedAt());
                    return row;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "studentId", studentId,
                "studentName", studentOpt.get().getFullName(),
                "zprn", studentOpt.get().getZprn() != null ? studentOpt.get().getZprn() : "",
                "history", history
        ));
    }

    @GetMapping("/subject-assignments")
    public ResponseEntity<?> listSubjectAssignments() {
        Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));
        Map<String, Subject> subjectMap = subjectService.findAllSubjects().stream()
                .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
        Map<String, User> teacherMap = userService.findAllTeachers().stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

        return ResponseEntity.ok(buildEnrichedAssignments(
                subjectAssignmentService.findAll(), subjectMap, teacherMap, classMap));
    }

    @DeleteMapping("/subject-assignments/{id}")
    public ResponseEntity<?> deleteSubjectAssignment(@PathVariable String id) {
        if (subjectAssignmentService.findById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Subject assignment not found"));
        }
        subjectAssignmentService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Subject assignment removed successfully"));
    }

    @GetMapping("/attendance")
    public ResponseEntity<?> filterAttendance(
            @RequestParam(required = false) String classId,
            @RequestParam(required = false) String division,
            @RequestParam(required = false) String subjectId,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String date) {

        LocalDate targetDate = null;
        if (date != null && !date.isBlank()) {
            try {
                targetDate = LocalDate.parse(date.trim());
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid date format. Use yyyy-MM-dd"));
            }
        }

        String normDivision = (division != null && !division.isBlank()) ? division.trim().toUpperCase() : null;

        Map<String, User> studentMap = new HashMap<>();
        for (User s : userService.findApprovedStudents()) {
            studentMap.put(s.getId(), s);
        }
        for (User s : userService.findPendingStudents()) {
            studentMap.put(s.getId(), s);
        }
        Map<String, Subject> subjectMap = subjectService.findAllSubjects().stream()
                .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
        Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
                .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

        final LocalDate finalDate = targetDate;
        List<Map<String, Object>> rows = attendanceService.findAll().stream()
                .filter(a -> {
                    if (studentId != null && !studentId.isBlank() && !studentId.equals(a.getStudentId())) return false;
                    if (subjectId != null && !subjectId.isBlank() && !subjectId.equals(a.getSubjectId())) return false;

                    User stu = studentMap.get(a.getStudentId());
                    String effectiveClassId = a.getClassId() != null ? a.getClassId() : (stu != null ? stu.getClassId() : null);
                    String effectiveDiv = a.getDivision() != null ? a.getDivision() : (stu != null ? stu.getAssignedDivision() : null);

                    if (classId != null && !classId.isBlank() && !classId.equals(effectiveClassId)) return false;
                    if (normDivision != null && (effectiveDiv == null || !normDivision.equals(effectiveDiv.trim().toUpperCase()))) return false;

                    if (finalDate != null) {
                        LocalDate recDate = a.getAttendanceDay() != null ? a.getAttendanceDay() : parseDateInIST(a.getAttendanceDate());
                        if (!finalDate.equals(recDate)) return false;
                    }
                    return true;
                })
                .sorted(Comparator.comparing(Attendance::getAttendanceDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(a -> {
                    User stu = studentMap.get(a.getStudentId());
                    Subject subj = subjectMap.get(a.getSubjectId());
                    String effClassId = a.getClassId() != null ? a.getClassId() : (stu != null ? stu.getClassId() : null);
                    ClassEntity cls = effClassId != null ? classMap.get(effClassId) : null;
                    String effDiv = a.getDivision() != null ? a.getDivision() : (stu != null ? stu.getAssignedDivision() : null);

                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", a.getId());
                    row.put("studentId", a.getStudentId());
                    row.put("studentName", stu != null ? stu.getFullName() : "Unknown");
                    row.put("zprn", stu != null ? stu.getZprn() : null);
                    row.put("subjectId", a.getSubjectId());
                    row.put("subjectName", subj != null ? subj.getSubjectName() : "Unknown");
                    row.put("subjectCode", subj != null ? subj.getSubjectCode() : null);
                    row.put("classId", effClassId);
                    row.put("className", cls != null ? cls.getClassName() : null);
                    row.put("division", effDiv);
                    row.put("attendanceDate", a.getAttendanceDate());
                    row.put("attendanceDay", a.getAttendanceDay());
                    row.put("status", a.getStatus());
                    row.put("locationAddress", a.getLocationAddress());
                    row.put("latitude", a.getLatitude());
                    row.put("longitude", a.getLongitude());
                    return row;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(rows);
    }

    @GetMapping("/monthly-reports/preview")
    public ResponseEntity<?> previewConsolidatedMonthlyReports(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            List<Map<String, Object>> reports = monthlyReportService.generateConsolidatedMonthlyReport(month, year);
            return ResponseEntity.ok(Map.of(
                    "month", month,
                    "year", year,
                    "lateCountsAsPresent", monthlyReportService.isLateCountsAsPresent(),
                    "totalStudents", reports.size(),
                    "reports", reports
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/monthly-reports/status")
    public ResponseEntity<?> getMonthlyReportNotificationStatuses(
            @RequestParam int month,
            @RequestParam int year) {
        try {
            return ResponseEntity.ok(monthlyReportService.getNotificationStatuses(month, year));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/send-monthly-report")
    public ResponseEntity<?> sendMonthlyReport(
            @RequestBody Map<String, Integer> payload,
            Authentication authentication) {
        try {
            if (payload.get("month") == null || payload.get("year") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "month and year are required"));
            }
            int month = payload.get("month");
            int year = payload.get("year");
            String triggeredBy = authentication != null ? authentication.getName() : "ADMIN";
            return ResponseEntity.ok(monthlyReportService.sendConsolidatedMonthlyReports(month, year, triggeredBy));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to send monthly reports"));
        }
    }

    // ============================================================
    // SEND OVERALL ATTENDANCE REPORT
    // ============================================================

    @PostMapping("/send-overall-report")
    public ResponseEntity<?> sendOverallReport() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<User> students = userService.findApprovedStudents();
            List<Attendance> allAttendance = attendanceService.findAll();
            List<Subject> allSubjects = subjectService.findAllSubjects();
            List<ClassEntity> allClasses = classService.findAllClasses();
            List<SubjectAssignment> allAssignments = subjectAssignmentService.findAll();
            List<AttendanceToken> allTokens = attendanceTokenRepositoryService.findAll();

            Map<String, Subject> subjectMap = allSubjects.stream()
                    .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
            Map<String, ClassEntity> classMap = allClasses.stream()
                    .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));

            int sent = 0;
            int failed = 0;

            for (User student : students) {
                if (student.getParentEmail() == null || student.getParentEmail().isBlank()) continue;

                List<StudentClassHistory> history = studentClassHistoryService.getStudentHistory(student.getId());
                if (history.isEmpty() && student.getClassId() != null && student.getAssignedDivision() != null) {
                    StudentClassHistory h = new StudentClassHistory();
                    h.setStudentId(student.getId());
                    h.setClassId(student.getClassId());
                    h.setAssignedDivision(student.getAssignedDivision().trim().toUpperCase());
                    h.setStartDate(LocalDate.of(2000, 1, 1));
                    history = List.of(h);
                }
                if (history.isEmpty()) continue;

                Set<String> enrolledSubjects = new LinkedHashSet<>();
                for (StudentClassHistory h : history) {
                    String div = h.getAssignedDivision() != null ? h.getAssignedDivision().trim().toUpperCase() : "";
                    for (SubjectAssignment sa : allAssignments) {
                        if (h.getClassId().equals(sa.getClassId())
                                && sa.getDivision() != null
                                && div.equals(sa.getDivision().trim().toUpperCase())) {
                            enrolledSubjects.add(sa.getSubjectId());
                        }
                    }
                }
                if (enrolledSubjects.isEmpty()) continue;

                List<Map<String, String>> rows = new ArrayList<>();
                long overallTotal = 0;
                long overallPresent = 0;

                for (String subjectId : enrolledSubjects) {
                    Subject subject = subjectMap.get(subjectId);
                    if (subject == null) continue;

                    Set<LocalDate> classDates = new TreeSet<>();
                    for (AttendanceToken token : allTokens) {
                        if (!subjectId.equals(token.getSubjectId()) || token.getCreatedAt() == null) continue;
                        LocalDate tokenDate = parseDateInIST(token.getCreatedAt());
                        if (tokenDate == null || token.getClassId() == null || token.getDivision() == null) continue;

                        boolean matchesSegment = history.stream().anyMatch(h ->
                                token.getClassId().equals(h.getClassId())
                                        && h.getAssignedDivision() != null
                                        && token.getDivision().trim().equalsIgnoreCase(h.getAssignedDivision().trim())
                                        && (h.getStartDate() == null || !tokenDate.isBefore(h.getStartDate()))
                                        && (h.getEndDate() == null || !tokenDate.isAfter(h.getEndDate()))
                        );
                        if (matchesSegment) classDates.add(tokenDate);
                    }
                    if (classDates.isEmpty()) continue;

                    Set<LocalDate> presentDates = new HashSet<>();
                    for (Attendance att : allAttendance) {
                        if (!student.getId().equals(att.getStudentId())
                                || !subjectId.equals(att.getSubjectId())) continue;
                        boolean attended = "PRESENT".equalsIgnoreCase(att.getStatus())
                                || (monthlyReportService.isLateCountsAsPresent() && "LATE".equalsIgnoreCase(att.getStatus()));
                        if (!attended) continue;
                        LocalDate attDate = att.getAttendanceDay() != null
                                ? att.getAttendanceDay() : parseDateInIST(att.getAttendanceDate());
                        if (attDate != null && classDates.contains(attDate)) {
                            presentDates.add(attDate);
                        }
                    }

                    long total = classDates.size();
                    long present = presentDates.size();
                    long absent = Math.max(0, total - present);
                    overallTotal += total;
                    overallPresent += present;
                    double percentage = total > 0 ? Math.round((present * 10000.0) / total) / 100.0 : 0.0;

                    String dayWise = classDates.stream()
                            .map(d -> d + ":" + (presentDates.contains(d) ? "PRESENT" : "ABSENT"))
                            .collect(Collectors.joining(","));

                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("subject", subject.getSubjectName() + " (" + subject.getSubjectCode() + ")");
                    row.put("total", String.valueOf(total));
                    row.put("present", String.valueOf(present));
                    row.put("absent", String.valueOf(absent));
                    row.put("percent", String.valueOf(percentage));
                    row.put("dayWise", dayWise);
                    rows.add(row);
                }

                if (rows.isEmpty()) continue;
                double overallPct = overallTotal > 0 ? Math.round((overallPresent * 10000.0) / overallTotal) / 100.0 : 0.0;
                String statusLabel = overallPct >= 75.0 ? "GOOD" : (overallPct >= 60.0 ? "WARNING" : "LOW");
                ClassEntity cls = student.getClassId() != null ? classMap.get(student.getClassId()) : null;

                boolean success = emailService.sendMonthlyAttendanceReport(
                        List.of(student.getParentEmail().trim()),
                        student.getFullName(),
                        student.getZprn(),
                        student.getAdmissionAcademicYear(),
                        cls != null ? cls.getClassName() : null,
                        student.getAssignedDivision(),
                        String.valueOf(overallPct),
                        statusLabel,
                        "Overall (All Time)",
                        rows
                );
                if (success) sent++;
                else failed++;
            }

            String msg = "Overall report sent to " + sent + " parent email(s).";
            if (failed > 0) msg += " " + failed + " failed.";

            response.put("message", msg);
            response.put("sent", sent);
            response.put("failed", failed);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("error", "Failed to send overall reports");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private LocalDate parseDateInIST(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDateTime.parse(value).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return Instant.parse(value).atZone(IST).toLocalDate();
        } catch (Exception ignored) {
        }
        try {
            return OffsetDateTime.parse(value).atZoneSameInstant(IST).toLocalDate();
        } catch (Exception ignored) {
        }
        return null;
    }

// ASSIGN EXISTING SUBJECT TO TEACHER AND CLASS

// ASSIGN SUBJECT TO TEACHER, CLASS AND DIVISION
@PostMapping("/assign-subject")
public ResponseEntity<?> assignSubject(
        @RequestBody Map<String, String> payload) {

    Map<String, Object> response = new HashMap<>();

    try {
        String subjectId = payload.get("subjectId");
        String teacherId = payload.get("teacherId");
        String classId = payload.get("classId");
        String division = payload.get("division");

        if (subjectId == null || subjectId.isBlank()
                || teacherId == null || teacherId.isBlank()
                || classId == null || classId.isBlank()
                || division == null || division.isBlank()) {

            response.put("error",
                    "Subject, teacher, class and division are required");

            return ResponseEntity.badRequest().body(response);
        }

        Subject subject = subjectService.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        User teacher = userService.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (!teacher.isTeacher()) {
            throw new RuntimeException("Selected user is not a teacher");
        }

        if (classService.findById(classId).isEmpty()) {
            throw new RuntimeException("Class not found");
        }

        division = division.trim().toUpperCase();

        if (subjectAssignmentService.existsAssignment(
                subject.getId(), teacher.getId(), classId.trim(), division)) {

            response.put("error",
                    "This subject is already assigned to this teacher, class and division");

            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        com.attendance.entity.SubjectAssignment assignment =
                new com.attendance.entity.SubjectAssignment();

        assignment.setSubjectId(subjectId);
        assignment.setTeacherId(teacherId);
        assignment.setClassId(classId);
        assignment.setDivision(division);

        subjectAssignmentService.save(assignment);

        response.put("message", "Subject assigned successfully!");
        response.put("assignmentId", assignment.getId());
        response.put("subjectId", subjectId);
        response.put("teacherId", teacherId);
        response.put("classId", classId);
        response.put("division", division);

        return ResponseEntity.ok(response);

    } catch (RuntimeException e) {
        response.put("error", e.getMessage());
        return ResponseEntity.badRequest().body(response);

    } catch (Exception e) {
        response.put("error", "Failed to assign subject: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}

@GetMapping("/ai-anomalies")
public ResponseEntity<?> getAiAnomalies() {
    if (attendanceAuditService == null) {
        return ResponseEntity.ok(List.of());
    }
    Map<String, ClassEntity> classMap = classService.findAllClasses().stream()
            .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));
    Map<String, Subject> subjectMap = subjectService.findAllSubjects().stream()
            .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
    Map<String, User> stuMap = userService.findApprovedStudents().stream()
            .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    return ResponseEntity.ok(attendanceAuditService.buildAnomalyFeed(
            attendanceService.findAll(), stuMap, subjectMap, classMap));
}

@PostMapping("/ai-assistant")
public ResponseEntity<?> adminAiAssistant(@RequestBody(required = false) Map<String, String> payload) {
    String question = payload != null ? payload.get("question") : null;
    if (question == null || question.isBlank()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Question is required"));
    }
    if (geminiAiService == null) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", "AI service unavailable"));
    }

    List<ClassEntity> allClasses = classService.findAllClasses();
    List<Subject> allSubjects = subjectService.findAllSubjects();
    List<User> allTeachers = userService.findAllTeachers();
    List<User> approvedStudents = userService.findApprovedStudents();
    List<User> pendingStudents = userService.findPendingStudents();
    List<SubjectAssignment> allAssignments = subjectAssignmentService.findAll();
    List<Attendance> allAttendance = attendanceService.findAll();

    Map<String, ClassEntity> classMap = allClasses.stream()
            .collect(Collectors.toMap(ClassEntity::getId, c -> c, (a, b) -> a));
    Map<String, Subject> subjectMap = allSubjects.stream()
            .collect(Collectors.toMap(Subject::getId, s -> s, (a, b) -> a));
    Map<String, User> stuMap = approvedStudents.stream()
            .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

    List<Map<String, Object>> anomalies = attendanceAuditService != null
            ? attendanceAuditService.buildAnomalyFeed(allAttendance, stuMap, subjectMap, classMap)
            : List.of();

    Map<String, StudentClassHistory> currentHistMap = new HashMap<>();
    for (User s : approvedStudents) {
        studentClassHistoryService.getCurrentAssignment(s.getId()).ifPresent(h -> currentHistMap.put(s.getId(), h));
    }
    List<Map<String, Object>> atRiskStudents = attendanceInsightsService != null
            ? attendanceInsightsService.computeAtRiskStudentsForAssignments(
                    allAssignments, approvedStudents, currentHistMap, subjectMap,
                    attendanceTokenRepositoryService.findAll(), allAttendance)
            : List.of();

    Map<String, Object> ctx = new LinkedHashMap<>();
    ctx.put("stats", Map.of(
            "teachers", allTeachers.size(),
            "approvedStudents", approvedStudents.size(),
            "pendingStudents", pendingStudents.size(),
            "classes", allClasses.size(),
            "subjects", allSubjects.size(),
            "totalAttendanceRecords", allAttendance.size(),
            "flaggedAnomalies", anomalies.size(),
            "atRiskAlerts", atRiskStudents.size()
    ));
    ctx.put("atRiskStudents", atRiskStudents);
    ctx.put("anomalies", anomalies);

    return ResponseEntity.ok(geminiAiService.answerAttendanceQuestion(question, "ADMIN", ctx));
}

}