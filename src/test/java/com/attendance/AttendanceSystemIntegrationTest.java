package com.attendance;

import com.attendance.entity.Attendance;
import com.attendance.entity.AttendanceToken;
import com.attendance.entity.ClassEntity;
import com.attendance.entity.MonthlyReportNotification;
import com.attendance.entity.StudentClassHistory;
import com.attendance.entity.Subject;
import com.attendance.entity.SubjectAssignment;
import com.attendance.entity.User;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.AttendanceTokenRepository;
import com.attendance.repository.MonthlyReportNotificationRepository;
import com.attendance.repository.StudentClassHistoryRepository;
import com.attendance.repository.SubjectAssignmentRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.ClassService;
import com.attendance.service.EmailService;
import com.attendance.service.FaceAttendanceVerificationService;
import com.attendance.service.FaceEncryptionService;
import com.attendance.service.MonthlyReportService;
import com.attendance.service.SubjectService;
import com.attendance.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AttendanceSystemIntegrationTest {

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private ClassService classService;

    @Autowired
    private SubjectService subjectService;

    @Autowired
    private SubjectAssignmentRepository subjectAssignmentRepository;

    @Autowired
    private StudentClassHistoryRepository studentClassHistoryRepository;

    @Autowired
    private AttendanceTokenRepository attendanceTokenRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private MonthlyReportNotificationRepository notificationRepository;

    @Autowired
    private MonthlyReportService monthlyReportService;

    @Autowired
    private FaceEncryptionService faceEncryptionService;

    @MockBean
    private FaceAttendanceVerificationService faceAttendanceVerificationService;

    @MockBean
    private EmailService emailService;

    private ClassEntity fyClass;
    private ClassEntity syClass;
    private Subject javaSubject;
    private Subject dbmsSubject;
    private User teacherUser;
    private User studentFyB;
    private User studentFyA;
    private User studentSyB;

    @BeforeEach
    void setUp() throws Exception {
        notificationRepository.deleteAll();
        attendanceRepository.deleteAll();
        attendanceTokenRepository.deleteAll();
        subjectAssignmentRepository.deleteAll();
        studentClassHistoryRepository.deleteAll();

        // Preserve admin_test user if created, clean non-admin test entities
        for (User stu : userService.findApprovedStudents()) {
            userService.deleteUser(stu.getId());
        }
        for (User stu : userService.findPendingStudents()) {
            userService.deleteUser(stu.getId());
        }
        for (User t : userService.findAllTeachers()) {
            userService.deleteUser(t.getId());
        }

        fyClass = classService.findByClassCode("FY").orElseGet(() ->
                classService.createClass("First Year", "FY", "First Year"));
        syClass = classService.findByClassCode("SY").orElseGet(() ->
                classService.createClass("Second Year", "SY", "Second Year"));

        javaSubject = subjectService.findBySubjectCode("CS101-TEST").orElseGet(() -> {
            Subject s = new Subject();
            s.setSubjectName("Java Programming");
            s.setSubjectCode("CS101-TEST");
            return subjectService.saveSubject(s);
        });

        dbmsSubject = subjectService.findBySubjectCode("CS201-TEST").orElseGet(() -> {
            Subject s = new Subject();
            s.setSubjectName("DBMS");
            s.setSubjectCode("CS201-TEST");
            return subjectService.saveSubject(s);
        });

        teacherUser = new User();
        teacherUser.setUsername("teacher_alpha");
        teacherUser.setPassword("Teacher@123");
        teacherUser.setEmail("teacher_alpha@test.local");
        teacherUser.setFullName("Prof Alpha");
        teacherUser.setRoleId(1);
        teacherUser.setIsApproved(true);
        teacherUser = userService.saveUser(teacherUser);

        // Assign Teacher Alpha to multiple subjects, classes, and divisions
        assignSubjectToTeacher(javaSubject, teacherUser, fyClass, "A");
        assignSubjectToTeacher(javaSubject, teacherUser, fyClass, "B");
        assignSubjectToTeacher(dbmsSubject, teacherUser, syClass, "A");

        studentFyB = createStudent("stu_fyb", "ZPRN-FYB-01", "fyb@test.local", "parent_fyb@test.local", "Student FYB", true);
        userService.assignStudentClass(studentFyB.getId(), fyClass.getId(), "B", "admin_test", LocalDate.now(IST).minusDays(5));

        studentFyA = createStudent("stu_fya", "ZPRN-FYA-01", "fya@test.local", "parent_fya@test.local", "Student FYA", true);
        userService.assignStudentClass(studentFyA.getId(), fyClass.getId(), "A", "admin_test", LocalDate.now(IST).minusDays(5));

        studentSyB = createStudent("stu_syb", "ZPRN-SYB-01", "syb@test.local", "parent_syb@test.local", "Student SYB", true);
        userService.assignStudentClass(studentSyB.getId(), syClass.getId(), "B", "admin_test", LocalDate.now(IST).minusDays(5));

        // Default passing face match & liveness mocks
        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenReturn(0.82);
        when(faceAttendanceVerificationService.checkLiveness(any(byte[].class)))
                .thenReturn(new float[]{0.05f, 0.92f, 0.03f});
        when(emailService.sendMonthlyAttendanceReport(
                anyList(), anyString(), any(), any(), any(), any(), any(), any(), anyString(), anyList()))
                .thenReturn(true);
        when(emailService.sendMonthlyAttendanceReport(
                anyList(), anyString(), any(), any(), any(), any(), any(), any(), anyString(), anyList(), any()))
                .thenReturn(true);
    }

    private SubjectAssignment assignSubjectToTeacher(Subject subject, User teacher, ClassEntity cls, String div) {
        SubjectAssignment sa = new SubjectAssignment();
        sa.setSubjectId(subject.getId());
        sa.setTeacherId(teacher.getId());
        sa.setClassId(cls.getId());
        sa.setDivision(div);
        return subjectAssignmentRepository.save(sa);
    }

    private User createStudent(
            String username, String zprn, String email, String parentEmail, String fullName, boolean approved) {
        User s = new User();
        s.setUsername(username);
        s.setPassword("Student@123");
        s.setZprn(zprn);
        s.setEmail(email);
        s.setParentEmail(parentEmail);
        s.setFullName(fullName);
        s.setDepartment("Computer");
        s.setAdmissionAcademicYear("2026-27");
        s.setRequestedStudyYear("First Year");
        s.setRoleId(2);
        s.setIsApproved(approved);
        return userService.saveUser(s);
    }

    private MockMultipartFile dummyImage() {
        return new MockMultipartFile("image", "face.jpg", MediaType.IMAGE_JPEG_VALUE, new byte[]{1, 2, 3, 4});
    }

    private AttendanceToken generateQrTokenAsTeacher(Subject subject, ClassEntity cls, String div, double lat, double lon, int radius) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/teacher/subjects/" + subject.getId() + "/generate-qr")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("teacher_alpha").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "classId", cls.getId(),
                                "division", div,
                                "teacherLatitude", lat,
                                "teacherLongitude", lon,
                                "allowedRadius", radius
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        String tokenVal = json.get("qrToken").asText();
        return attendanceTokenRepository.findByToken(tokenVal).orElseThrow();
    }

    // ------------------------------------------------------------------
    // 1. REGISTRATION, APPROVAL & FACE ENCRYPTION
    // ------------------------------------------------------------------

    @Test
    void registration_duplicateZprnAndEmailRejected_pendingCannotApproveWithoutClass() throws Exception {
        Map<String, String> payload = Map.of(
                "username", "new_student_1",
                "password", "Pass@123",
                "email", "new1@test.local",
                "parentEmail", "p_new1@test.local",
                "fullName", "New Student",
                "zprn", "ZPRN-NEW-100",
                "department", "IT",
                "admissionAcademicYear", "2026-27",
                "requestedStudyYear", "First Year"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated());

        // Duplicate ZPRN (case-insensitive)
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "new_student_2",
                                "password", "Pass@123",
                                "email", "new2@test.local",
                                "fullName", "Another Student",
                                "zprn", "zprn-new-100",
                                "department", "IT",
                                "admissionAcademicYear", "2026-27",
                                "requestedStudyYear", "First Year"
                        ))))
                .andExpect(status().isConflict());

        // Duplicate Email
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "new_student_3",
                                "password", "Pass@123",
                                "email", "new1@test.local",
                                "fullName", "Third Student",
                                "zprn", "ZPRN-NEW-300",
                                "department", "IT",
                                "admissionAcademicYear", "2026-27",
                                "requestedStudyYear", "First Year"
                        ))))
                .andExpect(status().isConflict());

        User pending = userService.findByUsername("new_student_1").orElseThrow();
        assertThat(pending.getIsApproved()).isFalse();

        // Pending student blocked from student dashboard
        mockMvc.perform(get("/api/student/dashboard")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("new_student_1").roles("STUDENT")))
                .andExpect(status().isForbidden());

        // Admin cannot approve without assigning class + division first
        mockMvc.perform(post("/api/admin/master-access/approve")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin_test").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("id", pending.getId()))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void faceEncryptionRoundTrip_neverReturnsPlaintext() throws Exception {
        String sampleEmbedding = "[0.1234,-0.5678,0.9101]";
        String encrypted = faceEncryptionService.encrypt(sampleEmbedding);
        assertThat(encrypted).isNotEqualTo(sampleEmbedding);
        assertThat(encrypted).doesNotContain("0.1234");
        assertThat(faceEncryptionService.decrypt(encrypted)).isEqualTo(sampleEmbedding);
    }

    // ------------------------------------------------------------------
    // 2. CLASS ASSIGNMENT & PROMOTION HISTORY INTEGRITY
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(username = "admin_test", roles = {"ADMIN"})
    void classAssignment_validatesUuidAndDivisionAndPreservesPromotionHistory() throws Exception {
        User stu = createStudent("promo_stu", "ZPRN-PROMO-1", "promo@test.local", "p_promo@test.local", "Promo Student", false);

        // Reject null/empty division
        mockMvc.perform(post("/api/admin/assign-student-class")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", stu.getId(),
                                "classId", fyClass.getId(),
                                "assignedDivision", ""
                        ))))
                .andExpect(status().isBadRequest());

        // Reject invalid classId (such as classCode instead of UUID)
        mockMvc.perform(post("/api/admin/assign-student-class")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "studentId", stu.getId(),
                                "classId", "FY",
                                "assignedDivision", "A"
                        ))))
                .andExpect(status().isBadRequest());

        // Assign FY-A on day-10, FY-B on day-5, promote SY-A today
        LocalDate d1 = LocalDate.now(IST).minusDays(10);
        LocalDate d2 = LocalDate.now(IST).minusDays(5);
        LocalDate d3 = LocalDate.now(IST);

        userService.assignStudentClass(stu.getId(), fyClass.getId(), "A", "admin_test", d1);
        userService.assignStudentClass(stu.getId(), fyClass.getId(), "b", "admin_test", d2);
        User promoted = userService.assignStudentClass(stu.getId(), syClass.getId(), "A", "admin_test", d3);

        assertThat(promoted.getClassId()).isEqualTo(syClass.getId());
        assertThat(promoted.getAssignedDivision()).isEqualTo("A");

        List<StudentClassHistory> history = studentClassHistoryRepository.findByStudentIdOrderByStartDateDescCreatedAtDesc(stu.getId());
        assertThat(history).hasSize(3);
        assertThat(history.stream().filter(h -> h.getEndDate() == null).count()).isEqualTo(1);
        assertThat(history.get(0).getClassId()).isEqualTo(syClass.getId());
        assertThat(history.get(1).getEndDate()).isEqualTo(d3.minusDays(1));
        assertThat(history.get(2).getEndDate()).isEqualTo(d2.minusDays(1));
    }

    // ------------------------------------------------------------------
    // 3. TEACHER MULTI-CLASS / MULTI-DIVISION AUTHORIZATION
    // ------------------------------------------------------------------

    @Test
    @WithMockUser(username = "teacher_alpha", roles = {"TEACHER"})
    void teacherMultiAssignment_allowsAssignedGeneratesAndBlocksUnassigned() throws Exception {
        mockMvc.perform(get("/api/teacher/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjectAssignments.length()").value(3))
                .andExpect(jsonPath("$.classMap").exists());

        // Assigned: Java - FY - B succeeds
        mockMvc.perform(post("/api/teacher/subjects/" + javaSubject.getId() + "/generate-qr")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "classId", fyClass.getId(),
                                "division", "B",
                                "teacherLatitude", 18.5204,
                                "teacherLongitude", 73.8567,
                                "allowedRadius", 100
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.className").value("First Year"));

        // Unassigned: Java - FY - C forbidden
        mockMvc.perform(post("/api/teacher/subjects/" + javaSubject.getId() + "/generate-qr")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "classId", fyClass.getId(),
                                "division", "C",
                                "teacherLatitude", 18.5204,
                                "teacherLongitude", 73.8567,
                                "allowedRadius", 100
                        ))))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------
    // 4. QR ATTENDANCE, CLASS/DIVISION ISOLATION, EXPIRY, FACE & GEOFENCE
    // ------------------------------------------------------------------

    @Test
    void qrAttendance_enforcesClassDivisionExpiryFaceLivenessAndGeofence() throws Exception {
        AttendanceToken fyBToken = generateQrTokenAsTeacher(javaSubject, fyClass, "B", 18.5204, 73.8567, 100);

        // Wrong division (FY-A scans FY-B QR) -> 403
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fya").roles("STUDENT")))
                .andExpect(status().isForbidden());

        // Wrong class UUID (SY-B scans FY-B QR) -> 403
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_syb").roles("STUDENT")))
                .andExpect(status().isForbidden());

        // Outside geofence (~550m away vs 100m radius) -> 403
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5254")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isForbidden());

        // Invalid GPS coordinates -> 400
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "999.0")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isBadRequest());

        // Face mismatch -> 403
        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenReturn(0.20);
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isForbidden());

        // Liveness failure -> 403
        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenReturn(0.85);
        when(faceAttendanceVerificationService.checkLiveness(any(byte[].class)))
                .thenReturn(new float[]{0.45f, 0.15f, 0.40f});
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isForbidden());

        // Face verification unavailable -> 503 fail closed
        when(faceAttendanceVerificationService.checkLiveness(any(byte[].class)))
                .thenReturn(new float[]{0.05f, 0.92f, 0.03f});
        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenThrow(new RuntimeException("ONNX runtime error"));
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isServiceUnavailable());

        // Valid FY-B student -> 200 OK
        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenReturn(0.85);
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5205")
                        .param("longitude", "73.8568")
                        .param("locationAddress", "Lab 2")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PRESENT"));

        // Second attendance same day -> 409 Conflict
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5205")
                        .param("longitude", "73.8568")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isConflict());

        // Expired QR -> 400
        fyBToken.setExpiresAt(LocalDateTime.now(IST).minusMinutes(1).toString());
        attendanceTokenRepository.save(fyBToken);
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", fyBToken.getToken())
                        .param("latitude", "18.5205")
                        .param("longitude", "73.8568")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isBadRequest());

        // Malformed expiry fails closed
        AttendanceToken malformed = new AttendanceToken();
        malformed.setExpiresAt("not-a-timestamp");
        assertThat(malformed.isExpired()).isTrue();
    }

    // ------------------------------------------------------------------
    // 5. CONCURRENT DUPLICATE ATTENDANCE DB CONSTRAINT
    // ------------------------------------------------------------------

    @Test
    void concurrentMarkAttendance_allowsOnlyOneRowInDatabase() throws Exception {
        AttendanceToken token = generateQrTokenAsTeacher(javaSubject, fyClass, "B", 18.5204, 73.8567, 100);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);

        Callable<Void> task = () -> {
            ready.countDown();
            go.await();
            try {
                attendanceService.markAttendance(
                        studentFyB, javaSubject, 18.5204, 73.8567, "Concurrent Lab", token);
                successCount.incrementAndGet();
            } catch (Exception ignored) {
                // Expected conflict / data integrity exception for duplicate threads
            }
            return null;
        };

        List<Future<Void>> futures = List.of(
                pool.submit(task), pool.submit(task), pool.submit(task), pool.submit(task));
        ready.await();
        go.countDown();
        for (Future<Void> f : futures) {
            f.get();
        }
        pool.shutdown();

        assertThat(successCount.get()).isEqualTo(1);
        List<Attendance> saved = attendanceRepository.findAll();
        assertThat(saved).hasSize(1);
    }

    // ------------------------------------------------------------------
    // 6. CONSOLIDATED MONTHLY PARENT REPORT & PROMOTION SUPPORT
    // ------------------------------------------------------------------

    @Test
    void consolidatedMonthlyReport_sendsOneEmailPerStudentAndPreventsDuplicates() {
        YearMonth currentMonth = YearMonth.now(IST);
        LocalDate d1 = LocalDate.now(IST).minusDays(1);
        if (d1.getMonthValue() != currentMonth.getMonthValue()) {
            d1 = currentMonth.atDay(1);
        }
        LocalDate d2 = LocalDate.now(IST);

        // Session in FY-B (Java on d1) + Session in FY-A (Java on d1 - should not penalize studentFyB!)
        AttendanceToken tFyB = createHistoricalToken(javaSubject, fyClass, "B", d1);
        createHistoricalToken(javaSubject, fyClass, "A", d1);

        // Mark studentFyB present on d1 (while assigned to FY-B)
        Attendance att = attendanceService.markAttendance(studentFyB, javaSubject, 18.52, 73.85, "Room 1", tFyB);
        att.setAttendanceDate(d1.atTime(10, 5).toString());
        att.setAttendanceDay(d1);
        attendanceRepository.save(att);

        // Create second subject session in SY-A today (d2) and promote studentFyB mid-month (d2)
        createHistoricalToken(dbmsSubject, syClass, "A", d2);
        userService.assignStudentClass(studentFyB.getId(), syClass.getId(), "A", "admin_test", d2);

        List<Map<String, Object>> preview = monthlyReportService.generateConsolidatedMonthlyReport(
                currentMonth.getMonthValue(), currentMonth.getYear());

        Map<String, Object> fybReport = preview.stream()
                .filter(m -> studentFyB.getId().equals(m.get("studentId")))
                .findFirst()
                .orElseThrow();

        // Only 1 FY-B Java session + 1 SY-A DBMS session (not the FY-A Java session!)
        assertThat(((Number) fybReport.get("overallTotal")).longValue()).isEqualTo(2L);
        assertThat(((Number) fybReport.get("overallPresent")).longValue()).isEqualTo(1L);
        assertThat(fybReport.get("promotedDuringMonth")).isEqualTo(Boolean.TRUE);

        // First send -> 1 email sent to studentFyB's parent
        Map<String, Object> firstSend = monthlyReportService.sendConsolidatedMonthlyReportsForStudents(
                List.of(studentFyB.getId()),
                currentMonth.getMonthValue(),
                currentMonth.getYear(),
                "admin_test"
        );
        assertThat(firstSend.get("sent")).isEqualTo(1);

        // Second send -> duplicate prevented!
        Map<String, Object> secondSend = monthlyReportService.sendConsolidatedMonthlyReportsForStudents(
                List.of(studentFyB.getId()),
                currentMonth.getMonthValue(),
                currentMonth.getYear(),
                "admin_test"
        );
        assertThat(secondSend.get("sent")).isEqualTo(0);
        assertThat(secondSend.get("skippedAlreadySent")).isEqualTo(1);

        verify(emailService, times(1)).sendMonthlyAttendanceReport(
                anyList(), anyString(), any(), any(), any(), any(), any(), any(), anyString(), anyList(), any());

        List<MonthlyReportNotification> logs = notificationRepository.findBySubjectIdAndMonthAndYearOrderBySentAtDesc(
                MonthlyReportService.CONSOLIDATED_SUBJECT_ID,
                currentMonth.getMonthValue(),
                currentMonth.getYear()
        );
        assertThat(logs).hasSize(1);
        assertThat(logs.get(0).getStatus()).isEqualTo("SENT");
    }

    private AttendanceToken createHistoricalToken(Subject subject, ClassEntity cls, String div, LocalDate date) {
        AttendanceToken token = new AttendanceToken();
        token.setSubjectId(subject.getId());
        token.setClassId(cls.getId());
        token.setDivision(div);
        token.setTeacherId(teacherUser.getId());
        token.setToken("tok-" + java.util.UUID.randomUUID());
        token.setTeacherLatitude(18.5204);
        token.setTeacherLongitude(73.8567);
        token.setAllowedRadius(100);
        token.setIsActive(true);
        token.setCreatedAt(date.atTime(10, 0).toString());
        token.setExpiresAt(LocalDateTime.now(IST).plusMinutes(5).toString());
        return attendanceTokenRepository.save(token);
    }

    // ------------------------------------------------------------------
    // 7. SECURITY ACCESS CONTROL & JWT LOGIN
    // ------------------------------------------------------------------

    @Test
    void securityAccessControl_andJwtLogin_enforced() throws Exception {
        // Unauthenticated
        mockMvc.perform(get("/api/admin/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/teacher/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student/dashboard")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/face-test/encryption")).andExpect(status().isUnauthorized());

        // Login returns JWT token
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "stu_fyb",
                                "password", "Student@123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andReturn();

        String jwt = objectMapper.readTree(loginRes.getResponse().getContentAsString()).get("token").asText();

        // JWT grants access to /api/student/dashboard, but blocked (403) from Admin & Teacher endpoints
        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classEntity.classCode").value("FY"));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/teacher/dashboard")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------------
    // 8. REAL-WORLD ADMIN + MULTI-ASSIGNMENT TEACHER + MULTI-DIVISION QR
    // ------------------------------------------------------------------

    @Test
    void adminAndEmailLogin_plusFourTeacherAssignmentsIndependentQrWorkflow() throws Exception {
        // Admin login via username AND via email both issue valid ADMIN JWTs
        MvcResult adminLoginByUsername = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin_test",
                                "password", "AdminTest@123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String adminJwt = objectMapper.readTree(
                adminLoginByUsername.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin_test@attendance.local",
                                "password", "AdminTest@123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classes").isArray())
                .andExpect(jsonPath("$.subjectAssignments").isArray());

        // Setup 4th assignment: Python - TY - C on same teacher_alpha (FY-A, FY-B, SY-A, TY-C)
        ClassEntity tyClass = classService.findByClassCode("TY").orElseGet(() ->
                classService.createClass("Third Year", "TY", "Third Year"));
        Subject pythonSubject = subjectService.findBySubjectCode("PY-TEST").orElseGet(() -> {
            Subject s = new Subject();
            s.setSubjectName("Python");
            s.setSubjectCode("PY-TEST");
            return subjectService.saveSubject(s);
        });
        assignSubjectToTeacher(pythonSubject, teacherUser, tyClass, "C");

        User studentSyA = createStudent("stu_sya", "ZPRN-SYA-01", "sya@test.local", "p_sya@test.local", "Student SYA", true);
        userService.assignStudentClass(studentSyA.getId(), syClass.getId(), "A", "admin_test", LocalDate.now(IST).minusDays(3));

        User studentTyC = createStudent("stu_tyc", "ZPRN-TYC-01", "tyc@test.local", "p_tyc@test.local", "Student TYC", true);
        userService.assignStudentClass(studentTyC.getId(), tyClass.getId(), "C", "admin_test", LocalDate.now(IST).minusDays(3));

        // Assign via Admin add-subject reusing existing subjectCode (IT / PROG) to a teacher + class + division
        mockMvc.perform(post("/api/admin/add-subject")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin_test").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subjectName", "Java Programming",
                                "subjectCode", "CS101-TEST",
                                "teacherId", teacherUser.getId(),
                                "classId", syClass.getId(),
                                "division", "B"
                        ))))
                .andExpect(status().isOk());

        // Standalone creation with existing code & no full assignment still conflicts cleanly (409)
        mockMvc.perform(post("/api/admin/add-subject")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin_test").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "subjectName", "Java Programming",
                                "subjectCode", "CS101-TEST"
                        ))))
                .andExpect(status().isConflict());

        // Teacher reusing same subjectCode directly assigns to another class/division without "already exists" block
        mockMvc.perform(post("/api/teacher/add-subject")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("teacher_alpha").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "classId", tyClass.getId(),
                                "division", "A",
                                "subjectName", "Java Programming",
                                "subjectCode", "CS101-TEST"
                        ))))
                .andExpect(status().isOk());

        // Login as Teacher via email
        MvcResult teacherLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "teacher_alpha@test.local",
                                "password", "Teacher@123"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andReturn();
        String teacherJwt = objectMapper.readTree(teacherLogin.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/teacher/dashboard")
                        .header("Authorization", "Bearer " + teacherJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjectAssignments.length()").value(6));

        // Generate independent QRs for all 4 assignments
        AttendanceToken qrFyA = generateQrTokenAsTeacher(javaSubject, fyClass, "A", 18.5204, 73.8567, 100);
        AttendanceToken qrFyB = generateQrTokenAsTeacher(javaSubject, fyClass, "B", 18.5204, 73.8567, 100);
        AttendanceToken qrSyA = generateQrTokenAsTeacher(dbmsSubject, syClass, "A", 18.5204, 73.8567, 100);
        AttendanceToken qrTyC = generateQrTokenAsTeacher(pythonSubject, tyClass, "C", 18.5204, 73.8567, 200);

        // Matching student succeeds on each assignment, cross-division fails
        markQrExpectStatus("stu_fya", qrFyA.getToken(), 200);
        markQrExpectStatus("stu_fyb", qrFyB.getToken(), 200);
        markQrExpectStatus("stu_sya", qrSyA.getToken(), 200);
        markQrExpectStatus("stu_tyc", qrTyC.getToken(), 200);
        markQrExpectStatus("stu_tyc", qrFyB.getToken(), 403);
    }

    @Test
    void aiFeatures_riskAdvisorAnomalyDetectionAndAssistantRbac() throws Exception {
        // 1. Seed borderline similarity + GPS clone scenario on FY-A
        AttendanceToken qrFyA = generateQrTokenAsTeacher(javaSubject, fyClass, "A", 18.5204, 73.8567, 100);

        User studentFyA2 = createStudent("stu_fya2", "ZPRN-FYA-02", "fya2@test.local", "p_fya2@test.local", "Student FYA Two", true);
        userService.assignStudentClass(studentFyA2.getId(), fyClass.getId(), "A", "admin_test", LocalDate.now(IST).minusDays(5));

        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenReturn(0.47); // borderline similarity
        markQrExpectStatus("stu_fya", qrFyA.getToken(), 200);
        // Same exact coordinates for different student on same session triggers GPS clone + borderline flag
        markQrExpectStatus("stu_fya2", qrFyA.getToken(), 200);

        mockMvc.perform(get("/api/admin/ai-anomalies")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin_test").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        // Student dashboard returns AI Advisor risk analysis
        mockMvc.perform(get("/api/student/dashboard")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aiInsights.overallRiskLevel").exists())
                .andExpect(jsonPath("$.aiInsights.headlineRecommendation").exists());

        // Admin & Teacher AI Assistant work; Student is forbidden (403)
        mockMvc.perform(post("/api/admin/ai-assistant")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin_test").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("question", "Show GPS anomalies"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").isString())
                .andExpect(jsonPath("$.provider").value("LOCAL_ANALYTICS"));

        mockMvc.perform(post("/api/teacher/ai-assistant")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("teacher_alpha").roles("TEACHER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("question", "Who is at risk?"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").isString());

        mockMvc.perform(post("/api/admin/ai-assistant")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fyb").roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("question", "Hello"))))
                .andExpect(status().isForbidden());

        // Active challenge failure returns 403 when verification throws IllegalStateException
        User studentFyA3 = createStudent("stu_fya3", "ZPRN-FYA-03", "fya3@test.local", "p_fya3@test.local", "Student FYA Three", true);
        userService.assignStudentClass(studentFyA3.getId(), fyClass.getId(), "A", "admin_test", LocalDate.now(IST).minusDays(5));
        when(faceAttendanceVerificationService.verifyFace(any(User.class), any(byte[].class)))
                .thenReturn(0.85);
        when(faceAttendanceVerificationService.verifyActiveMotionChallenge(any(), any(), any(), any(), anyDouble(), anyDouble()))
                .thenThrow(new IllegalStateException("No head movement detected"));
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .file(new MockMultipartFile(
                                "challengeImage", "c.jpg", "image/jpeg", new byte[]{1, 2, 3}))
                        .param("challengeType", "HEAD_TURN")
                        .param("tokenValue", qrFyA.getToken())
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("stu_fya3").roles("STUDENT")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("No head movement detected"));
    }

    private void markQrExpectStatus(String username, String tokenValue, int expectedStatus) throws Exception {
        mockMvc.perform(multipart("/api/student/mark-attendance-qr")
                        .file(dummyImage())
                        .param("tokenValue", tokenValue)
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .param("locationAddress", "Classroom")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(username).roles("STUDENT")))
                .andExpect(status().is(expectedStatus));
    }
}
