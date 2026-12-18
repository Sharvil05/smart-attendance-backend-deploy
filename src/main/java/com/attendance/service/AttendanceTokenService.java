// //package com.attendance.service;
// //
// //import com.attendance.entity.AttendanceToken;
// //import com.attendance.entity.Subject;
// //import com.attendance.entity.User;
// //import org.springframework.beans.factory.annotation.Autowired;
// //import org.springframework.stereotype.Service;
// //
// //import java.time.Duration;
// //import java.time.LocalDateTime;
// //import java.time.format.DateTimeFormatter;
// //import java.util.List;
// //import java.util.Optional;
// //import java.util.UUID;
// //
// //@Service
// //public class AttendanceTokenService {
// //
// //    private static final Duration DEFAULT_VALIDITY = Duration.ofMinutes(2);
// //    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
// //
// //    @Autowired
// //    private FirebaseAttendanceTokenService firebaseAttendanceTokenService;
// //
// //    public AttendanceToken generateToken(User teacher, Subject subject) {
// //        return generateToken(teacher, subject, null, null, DEFAULT_VALIDITY);
// //    }
// //
// //    public AttendanceToken generateToken(User teacher, Subject subject, Double teacherLatitude, Double teacherLongitude) {
// //        return generateToken(teacher, subject, teacherLatitude, teacherLongitude, DEFAULT_VALIDITY);
// //    }
// //
// //    public AttendanceToken generateToken(User teacher, Subject subject, Duration validity) {
// //        return generateToken(teacher, subject, null, null, validity);
// //    }
// //
// //    public AttendanceToken generateToken(User teacher, Subject subject, Double teacherLatitude, Double teacherLongitude, Duration validity) {
// //        LocalDateTime now = LocalDateTime.now();
// //
// //        // deactivate expired tokens
// //        deactivateExpiredTokens(subject);
// //
// //        AttendanceToken token = new AttendanceToken();
// //        token.setTeacherId(teacher.getId());
// //        token.setSubjectId(subject.getId());
// //        token.setToken(UUID.randomUUID().toString());
// //        token.setCreatedAt(now.format(DATE_FORMATTER));
// //        token.setExpiresAt(now.plus(validity).format(DATE_FORMATTER));
// //        token.setIsActive(true);
// //        token.setTeacherLatitude(teacherLatitude);
// //        token.setTeacherLongitude(teacherLongitude);
// //
// //        return firebaseAttendanceTokenService.save(token);
// //    }
// //
// //    public Optional<AttendanceToken> getActiveToken(String tokenValue) {
// //        Optional<AttendanceToken> tokenOptional = firebaseAttendanceTokenService.findByTokenAndIsActiveTrue(tokenValue);
// //        tokenOptional.ifPresent(this::deactivateIfExpired);
// //        return tokenOptional.filter(tok -> !tok.isExpired() && Boolean.TRUE.equals(tok.getIsActive()));
// //    }
// //
// //    public Optional<AttendanceToken> getLatestActiveTokenForSubject(Subject subject) {
// //        List<AttendanceToken> tokens = firebaseAttendanceTokenService.findActiveTokensForSubject(subject, LocalDateTime.now());
// //        if (tokens.isEmpty()) {
// //            return Optional.empty();
// //        }
// //        AttendanceToken token = tokens.get(0);
// //        deactivateIfExpired(token);
// //        if (!Boolean.TRUE.equals(token.getIsActive()) || token.isExpired()) {
// //            return Optional.empty();
// //        }
// //        return Optional.of(token);
// //    }
// //
// //    public void deactivateExpiredTokens(Subject subject) {
// //        LocalDateTime now = LocalDateTime.now();
// //        List<AttendanceToken> tokens = firebaseAttendanceTokenService
// //                .findBySubjectAndIsActiveTrueAndExpiresAtBefore(subject, now);
// //        tokens.forEach(token -> {
// //            token.setIsActive(false);
// //            firebaseAttendanceTokenService.save(token);
// //        });
// //    }
// //
// //    public void deactivateToken(AttendanceToken token) {
// //        token.setIsActive(false);
// //        firebaseAttendanceTokenService.save(token);
// //    }
// //
// //    private void deactivateIfExpired(AttendanceToken token) {
// //        if (token.isExpired() && Boolean.TRUE.equals(token.getIsActive())) {
// //            token.setIsActive(false);
// //            firebaseAttendanceTokenService.save(token);
// //        }
// //    }
// //}
// //

// // package com.attendance.service;

// // import com.attendance.entity.AttendanceToken;
// // import com.attendance.entity.Subject;
// // import com.attendance.entity.User;
// // import org.springframework.beans.factory.annotation.Autowired;
// // import org.springframework.stereotype.Service;

// // import java.time.Duration;
// // import java.time.LocalDateTime;
// // import java.time.format.DateTimeFormatter;
// // import java.util.List;
// // import java.util.Optional;
// // import java.util.UUID;

// // @Service
// // public class AttendanceTokenService {

// //     private static final Duration DEFAULT_VALIDITY = Duration.ofMinutes(2);
// //     private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

// //     @Autowired
// //     private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

// //     public AttendanceToken generateToken(User teacher, Subject subject) {
// //         return generateToken(teacher, subject, null, null, DEFAULT_VALIDITY);
// //     }

// //     public AttendanceToken generateToken(User teacher, Subject subject, Double teacherLatitude, Double teacherLongitude) {
// //         return generateToken(teacher, subject, teacherLatitude, teacherLongitude, DEFAULT_VALIDITY);
// //     }

// //     public AttendanceToken generateToken(User teacher, Subject subject, Duration validity) {
// //         return generateToken(teacher, subject, null, null, validity);
// //     }

// //     // public AttendanceToken generateToken(User teacher, Subject subject, Double teacherLatitude, Double teacherLongitude, Duration validity) {
// //     //     LocalDateTime now = LocalDateTime.now();

// //     //     // deactivate expired tokens
// //     //     deactivateExpiredTokens(subject);

// //     //     AttendanceToken token = new AttendanceToken();
// //     //     token.setTeacherId(teacher.getId());
// //     //     token.setSubjectId(subject.getId());
// //     //     token.setToken(UUID.randomUUID().toString());
// //     //     token.setCreatedAt(now.format(DATE_FORMATTER));
// //     //     token.setExpiresAt(now.plus(validity).format(DATE_FORMATTER));
// //     //     token.setIsActive(true);
// //     //     token.setTeacherLatitude(teacherLatitude);
// //     //     token.setTeacherLongitude(teacherLongitude);

// //     //     return attendanceTokenRepositoryService.save(token);
// //     // }



// // public AttendanceToken generateToken(
// //         User teacher,
// //         Subject subject,
// //         Double teacherLatitude,
// //         Double teacherLongitude,
// //         Duration validity) {

// //     return generateToken(
// //             teacher, subject, teacherLatitude,
// //             teacherLongitude, 100, validity
// //     );
// // }

// // public AttendanceToken generateToken(
// //         User teacher,
// //         Subject subject,
// //         Double teacherLatitude,
// //         Double teacherLongitude,
// //         Integer allowedRadius,
// //         Duration validity) {

// //     LocalDateTime now = LocalDateTime.now();

// //     // Deactivate expired tokens
// //     deactivateExpiredTokens(subject);

// //     AttendanceToken token = new AttendanceToken();

// //     token.setTeacherId(teacher.getId());
// //     token.setSubjectId(subject.getId());
// //     token.setToken(UUID.randomUUID().toString());
// //     token.setCreatedAt(now.format(DATE_FORMATTER));
// //     token.setExpiresAt(now.plus(validity).format(DATE_FORMATTER));
// //     token.setIsActive(true);

// //     token.setTeacherLatitude(teacherLatitude);
// //     token.setTeacherLongitude(teacherLongitude);

// //     token.setAllowedRadius(allowedRadius);

// //     return attendanceTokenRepositoryService.save(token);
// // }


// //     public Optional<AttendanceToken> getActiveToken(String tokenValue) {
// //         Optional<AttendanceToken> tokenOptional = attendanceTokenRepositoryService.findByTokenAndIsActiveTrue(tokenValue);
// //         tokenOptional.ifPresent(this::deactivateIfExpired);
// //         return tokenOptional.filter(tok -> !tok.isExpired() && Boolean.TRUE.equals(tok.getIsActive()));
// //     }

// //     public Optional<AttendanceToken> getLatestActiveTokenForSubject(Subject subject) {
// //         List<AttendanceToken> tokens = attendanceTokenRepositoryService.findActiveTokensForSubject(subject, LocalDateTime.now());
// //         if (tokens.isEmpty()) {
// //             return Optional.empty();
// //         }
// //         AttendanceToken token = tokens.get(0);
// //         deactivateIfExpired(token);
// //         if (!Boolean.TRUE.equals(token.getIsActive()) || token.isExpired()) {
// //             return Optional.empty();
// //         }
// //         return Optional.of(token);
// //     }

// //     public void deactivateExpiredTokens(Subject subject) {
// //         LocalDateTime now = LocalDateTime.now();
// //         List<AttendanceToken> tokens = attendanceTokenRepositoryService
// //                 .findBySubjectAndIsActiveTrueAndExpiresAtBefore(subject, now);
// //         tokens.forEach(token -> {
// //             token.setIsActive(false);
// //             attendanceTokenRepositoryService.save(token);
// //         });
// //     }

// //     public void deactivateToken(AttendanceToken token) {
// //         token.setIsActive(false);
// //         attendanceTokenRepositoryService.save(token);
// //     }

// //     private void deactivateIfExpired(AttendanceToken token) {
// //         if (token.isExpired() && Boolean.TRUE.equals(token.getIsActive())) {
// //             token.setIsActive(false);
// //             attendanceTokenRepositoryService.save(token);
// //         }
// //     }
// // }



// package com.attendance.service;

// import com.attendance.entity.AttendanceToken;
// import com.attendance.entity.Subject;
// import com.attendance.entity.User;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;

// import java.time.Duration;
// import java.time.LocalDateTime;
// import java.time.format.DateTimeFormatter;
// import java.util.List;
// import java.util.Optional;
// import java.util.UUID;

// @Service
// public class AttendanceTokenService {

//     private static final Duration DEFAULT_VALIDITY = Duration.ofMinutes(2);
//     private static final DateTimeFormatter DATE_FORMATTER =
//             DateTimeFormatter.ISO_LOCAL_DATE_TIME;

//     @Autowired
//     private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

//     public AttendanceToken generateToken(User teacher, Subject subject) {
//         return generateToken(teacher, subject, null, null, DEFAULT_VALIDITY);
//     }

//     public AttendanceToken generateToken(
//             User teacher,
//             Subject subject,
//             Double teacherLatitude,
//             Double teacherLongitude) {

//         return generateToken(
//                 teacher, subject, teacherLatitude,
//                 teacherLongitude, DEFAULT_VALIDITY
//         );
//     }

//     public AttendanceToken generateToken(
//             User teacher,
//             Subject subject,
//             Duration validity) {

//         return generateToken(
//                 teacher, subject, null, null, validity
//         );
//     }

//     public AttendanceToken generateToken(
//             User teacher,
//             Subject subject,
//             Double teacherLatitude,
//             Double teacherLongitude,
//             Duration validity) {

//         return generateToken(
//                 teacher, subject, null, null,
//                 teacherLatitude, teacherLongitude, 100, validity
//         );
//     }

//     public AttendanceToken generateToken(
//             User teacher,
//             Subject subject,
//             Double teacherLatitude,
//             Double teacherLongitude,
//             Integer allowedRadius,
//             Duration validity) {

//         return generateToken(
//                 teacher, subject, null, null,
//                 teacherLatitude, teacherLongitude,
//                 allowedRadius, validity
//         );
//     }

//     // Generate a QR token for a specific class and division
//     public AttendanceToken generateToken(
//             User teacher,
//             Subject subject,
//             String classId,
//             String division,
//             Double teacherLatitude,
//             Double teacherLongitude,
//             Integer allowedRadius,
//             Duration validity) {

//         LocalDateTime now = LocalDateTime.now();

//         deactivateExpiredTokens(subject);

//         AttendanceToken token = new AttendanceToken();

//         token.setTeacherId(teacher.getId());
//         token.setSubjectId(subject.getId());

//         token.setClassId(classId);
//         token.setDivision(
//                 division == null ? null : division.trim().toUpperCase()
//         );

//         token.setToken(UUID.randomUUID().toString());
//         token.setCreatedAt(now.format(DATE_FORMATTER));
//         token.setExpiresAt(now.plus(validity).format(DATE_FORMATTER));
//         token.setIsActive(true);

//         token.setTeacherLatitude(teacherLatitude);
//         token.setTeacherLongitude(teacherLongitude);
//         token.setAllowedRadius(allowedRadius);

//         return attendanceTokenRepositoryService.save(token);
//     }

//     public Optional<AttendanceToken> getActiveToken(String tokenValue) {

//         Optional<AttendanceToken> tokenOptional =
//                 attendanceTokenRepositoryService
//                         .findByTokenAndIsActiveTrue(tokenValue);

//         tokenOptional.ifPresent(this::deactivateIfExpired);

//         return tokenOptional.filter(
//                 token -> !token.isExpired()
//                         && Boolean.TRUE.equals(token.getIsActive())
//         );
//     }

//     public Optional<AttendanceToken> getLatestActiveTokenForSubject(
//             Subject subject) {

//         List<AttendanceToken> tokens =
//                 attendanceTokenRepositoryService
//                         .findActiveTokensForSubject(subject, LocalDateTime.now());

//         if (tokens.isEmpty()) {
//             return Optional.empty();
//         }

//         AttendanceToken token = tokens.get(0);

//         deactivateIfExpired(token);

//         if (!Boolean.TRUE.equals(token.getIsActive()) || token.isExpired()) {
//             return Optional.empty();
//         }

//         return Optional.of(token);
//     }

//     public void deactivateExpiredTokens(Subject subject) {

//         LocalDateTime now = LocalDateTime.now();

//         List<AttendanceToken> tokens =
//                 attendanceTokenRepositoryService
//                         .findBySubjectAndIsActiveTrueAndExpiresAtBefore(
//                                 subject, now
//                         );

//         tokens.forEach(token -> {
//             token.setIsActive(false);
//             attendanceTokenRepositoryService.save(token);
//         });
//     }

//     public void deactivateToken(AttendanceToken token) {
//         token.setIsActive(false);
//         attendanceTokenRepositoryService.save(token);
//     }

//     private void deactivateIfExpired(AttendanceToken token) {

//         if (token.isExpired()
//                 && Boolean.TRUE.equals(token.getIsActive())) {

//             token.setIsActive(false);
//             attendanceTokenRepositoryService.save(token);
//         }
//     }
// }



package com.attendance.service;

import com.attendance.entity.AttendanceToken;
import com.attendance.entity.Subject;
import com.attendance.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceTokenService {

    private static final Duration DEFAULT_VALIDITY = Duration.ofMinutes(2);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Autowired
    private JpaAttendanceTokenRepositoryService attendanceTokenRepositoryService;

    private String generateUnpredictableToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public AttendanceToken generateToken(User teacher, Subject subject) {
        return generateToken(teacher, subject, null, null, DEFAULT_VALIDITY);
    }

    public AttendanceToken generateToken(
            User teacher,
            Subject subject,
            Double teacherLatitude,
            Double teacherLongitude) {
        return generateToken(teacher, subject, teacherLatitude, teacherLongitude, DEFAULT_VALIDITY);
    }

    public AttendanceToken generateToken(
            User teacher,
            Subject subject,
            Duration validity) {
        return generateToken(teacher, subject, null, null, validity);
    }

    public AttendanceToken generateToken(
            User teacher,
            Subject subject,
            Double teacherLatitude,
            Double teacherLongitude,
            Duration validity) {
        return generateToken(teacher, subject, null, null, teacherLatitude, teacherLongitude, 100, validity);
    }

    public AttendanceToken generateToken(
            User teacher,
            Subject subject,
            Double teacherLatitude,
            Double teacherLongitude,
            Integer allowedRadius,
            Duration validity) {
        return generateToken(teacher, subject, null, null, teacherLatitude, teacherLongitude, allowedRadius, validity);
    }

    // Generate QR token for a specific class and division
    @Transactional
    public AttendanceToken generateToken(
            User teacher,
            Subject subject,
            String classId,
            String division,
            Double teacherLatitude,
            Double teacherLongitude,
            Integer allowedRadius,
            Duration validity) {

        if (teacher == null || subject == null) {
            throw new IllegalArgumentException("Teacher and subject are required");
        }
        if (classId == null || classId.isBlank() || division == null || division.isBlank()) {
            throw new IllegalArgumentException("Class ID and division are required");
        }

        String normalizedDivision = division.trim().toUpperCase();
        String trimmedClassId = classId.trim();
        LocalDateTime now = LocalDateTime.now(IST);

        deactivateExpiredTokens(subject);
        deactivateActiveTokensForDivision(subject.getId(), trimmedClassId, normalizedDivision);

        AttendanceToken token = new AttendanceToken();
        token.setTeacherId(teacher.getId());
        token.setSubjectId(subject.getId());
        token.setClassId(trimmedClassId);
        token.setDivision(normalizedDivision);
        token.setToken(generateUnpredictableToken());
        token.setCreatedAt(now.format(DATE_FORMATTER));
        token.setExpiresAt(now.plus(validity).format(DATE_FORMATTER));
        token.setIsActive(true);
        token.setTeacherLatitude(teacherLatitude);
        token.setTeacherLongitude(teacherLongitude);
        token.setAllowedRadius(allowedRadius != null ? allowedRadius : 100);

        return attendanceTokenRepositoryService.save(token);
    }

    @Transactional
    public Optional<AttendanceToken> getActiveToken(String tokenValue) {
        if (tokenValue == null || tokenValue.isBlank()) {
            return Optional.empty();
        }
        Optional<AttendanceToken> tokenOptional =
                attendanceTokenRepositoryService.findByTokenAndIsActiveTrue(tokenValue.trim());

        tokenOptional.ifPresent(this::deactivateIfExpired);

        return tokenOptional.filter(
                token -> !token.isExpired() && Boolean.TRUE.equals(token.getIsActive())
        );
    }

    public Optional<AttendanceToken> getLatestActiveTokenForSubject(Subject subject) {
        List<AttendanceToken> tokens =
                attendanceTokenRepositoryService.findActiveTokensForSubject(subject, LocalDateTime.now(IST));

        if (tokens.isEmpty()) {
            return Optional.empty();
        }

        AttendanceToken token = tokens.get(0);
        deactivateIfExpired(token);

        if (!Boolean.TRUE.equals(token.getIsActive()) || token.isExpired()) {
            return Optional.empty();
        }

        return Optional.of(token);
    }

    // Get latest active QR token for a specific class and division
    @Transactional
    public Optional<AttendanceToken> getLatestActiveTokenForSubjectAndDivision(
            Subject subject,
            String classId,
            String division) {

        if (subject == null || classId == null || classId.isBlank()
                || division == null || division.isBlank()) {
            return Optional.empty();
        }

        List<AttendanceToken> tokens =
                attendanceTokenRepositoryService.findActiveTokensForSubjectAndDivision(
                        subject.getId(),
                        classId.trim(),
                        division.trim().toUpperCase(),
                        LocalDateTime.now(IST)
                );

        if (tokens.isEmpty()) {
            return Optional.empty();
        }

        AttendanceToken token = tokens.get(0);
        deactivateIfExpired(token);

        if (!Boolean.TRUE.equals(token.getIsActive()) || token.isExpired()) {
            return Optional.empty();
        }

        return Optional.of(token);
    }

    public void deactivateExpiredTokens(Subject subject) {
        LocalDateTime now = LocalDateTime.now(IST);

        List<AttendanceToken> tokens =
                attendanceTokenRepositoryService.findBySubjectAndIsActiveTrueAndExpiresAtBefore(subject, now);

        tokens.forEach(token -> {
            token.setIsActive(false);
            attendanceTokenRepositoryService.save(token);
        });
    }

    public void deactivateActiveTokensForDivision(String subjectId, String classId, String division) {
        List<AttendanceToken> activeTokens =
                attendanceTokenRepositoryService.findAllActiveTokensForSubjectAndDivision(
                        subjectId, classId, division);
        for (AttendanceToken oldToken : activeTokens) {
            if (Boolean.TRUE.equals(oldToken.getIsActive())) {
                oldToken.setIsActive(false);
                attendanceTokenRepositoryService.save(oldToken);
            }
        }
    }

    public void deactivateToken(AttendanceToken token) {
        token.setIsActive(false);
        attendanceTokenRepositoryService.save(token);
    }

    private void deactivateIfExpired(AttendanceToken token) {
        if (token.isExpired() && Boolean.TRUE.equals(token.getIsActive())) {
            token.setIsActive(false);
            attendanceTokenRepositoryService.save(token);
        }
    }
}
