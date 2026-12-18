////package com.attendance.entity;
////
////import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
////import jakarta.validation.constraints.Email;
////import jakarta.validation.constraints.NotBlank;
////import jakarta.validation.constraints.Size;
////
////@JsonIgnoreProperties(ignoreUnknown = true)
////public class User {
////
////    private String id;
////
////    @NotBlank(message = "Username is required")
////    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
////    private String username;
////
////    @NotBlank(message = "Password is required")
////    @Size(min = 6, message = "Password must be at least 6 characters")
////    private String password;
////
////    @NotBlank(message = "Email is required")
////    @Email(message = "Please provide a valid email")
////    private String email;
////
////    @NotBlank(message = "Full name is required")
////    private String fullName;
////
////    private Integer roleId; // 0=Admin, 1=Teacher, 2=Student
////
////    private Boolean isApproved = false;
////
////    private String createdAt;
////
////    private String parentEmail;
////
////    // Constructors
////    public User() {
////        this.createdAt = java.time.LocalDateTime.now().toString();
////    }
////
////    public User(String username, String password, String email, String fullName, Integer roleId) {
////        this();
////        this.username = username;
////        this.password = password;
////        this.email = email;
////        this.fullName = fullName;
////        this.roleId = roleId;
////    }
////
////    // Getters and Setters
////    public String getId() {
////        return id;
////    }
////
////    public void setId(String id) {
////        this.id = id;
////    }
////
////    public String getUsername() {
////        return username;
////    }
////
////    public void setUsername(String username) {
////        this.username = username;
////    }
////
////    public String getPassword() {
////        return password;
////    }
////
////    public void setPassword(String password) {
////        this.password = password;
////    }
////
////    public String getEmail() {
////        return email;
////    }
////
////    public void setEmail(String email) {
////        this.email = email;
////    }
////
////    public String getFullName() {
////        return fullName;
////    }
////
////    public void setFullName(String fullName) {
////        this.fullName = fullName;
////    }
////
////    public Integer getRoleId() {
////        return roleId;
////    }
////
////    public void setRoleId(Integer roleId) {
////        this.roleId = roleId;
////    }
////
////    public Boolean getIsApproved() {
////        return isApproved;
////    }
////
////    public void setIsApproved(Boolean isApproved) {
////        this.isApproved = isApproved;
////    }
////
////    public String getCreatedAt() {
////        return createdAt;
////    }
////
////    public void setCreatedAt(String createdAt) {
////        this.createdAt = createdAt;
////    }
////
////    public String getParentEmail() {
////        return parentEmail;
////    }
////
////    public void setParentEmail(String parentEmail) {
////        this.parentEmail = parentEmail;
////    }
////
////    // Helper methods
////    public boolean isAdmin() {
////        return roleId != null && roleId == 0;
////    }
////
////    public boolean isTeacher() {
////        return roleId != null && roleId == 1;
////    }
////
////    public boolean isStudent() {
////        return roleId != null && roleId == 2;
////    }
////}
////
//
//package com.attendance.entity;
//
//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//import com.google.firebase.database.IgnoreExtraProperties;
//import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Size;
//
//@JsonIgnoreProperties(ignoreUnknown = true)
//@IgnoreExtraProperties
//public class User {
//
//    private String id;
//
//    @NotBlank(message = "Username is required")
//    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
//    private String username;
//
//    @NotBlank(message = "Password is required")
//    @Size(min = 6, message = "Password must be at least 6 characters")
//    private String password;
//
//    @NotBlank(message = "Email is required")
//    @Email(message = "Please provide a valid email")
//    private String email;
//
//    @NotBlank(message = "Full name is required")
//    private String fullName;
//
//    /**
//     * 0 = Admin
//     * 1 = Teacher
//     * 2 = Student
//     */
//    private Integer roleId;
//
//    private Boolean isApproved = false;
//
//    private String createdAt;
//
//    private String parentEmail;
//
//    // =========================
//    // Constructors
//    // =========================
//
//    public User() {
//        this.createdAt = java.time.LocalDateTime.now().toString();
//    }
//
//    public User(String username,
//                String password,
//                String email,
//                String fullName,
//                Integer roleId) {
//
//        this();
//
//        this.username = username;
//        this.password = password;
//        this.email = email;
//        this.fullName = fullName;
//        this.roleId = roleId;
//    }
//
//    // =========================
//    // Getters and Setters
//    // =========================
//
//    public String getId() {
//        return id;
//    }
//
//    public void setId(String id) {
//        this.id = id;
//    }
//
//    public String getUsername() {
//        return username;
//    }
//
//    public void setUsername(String username) {
//        this.username = username;
//    }
//
//    public String getPassword() {
//        return password;
//    }
//
//    public void setPassword(String password) {
//        this.password = password;
//    }
//
//    public String getEmail() {
//        return email;
//    }
//
//    public void setEmail(String email) {
//        this.email = email;
//    }
//
//    public String getFullName() {
//        return fullName;
//    }
//
//    public void setFullName(String fullName) {
//        this.fullName = fullName;
//    }
//
//    public Integer getRoleId() {
//        return roleId;
//    }
//
//    public void setRoleId(Integer roleId) {
//        this.roleId = roleId;
//    }
//
//    public Boolean getIsApproved() {
//        return isApproved;
//    }
//
//    public void setIsApproved(Boolean isApproved) {
//        this.isApproved = isApproved;
//    }
//
//    public String getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(String createdAt) {
//        this.createdAt = createdAt;
//    }
//
//    public String getParentEmail() {
//        return parentEmail;
//    }
//
//    public void setParentEmail(String parentEmail) {
//        this.parentEmail = parentEmail;
//    }
//
//    // =========================
//    // Helper Methods
//    // =========================
//
//    public boolean isAdmin() {
//        return roleId != null && roleId == 0;
//    }
//
//    public boolean isTeacher() {
//        return roleId != null && roleId == 1;
//    }
//
//    public boolean isStudent() {
//        return roleId != null && roleId == 2;
//    }
//}

package com.attendance.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(length=36)
    private String id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Column(nullable=false, unique=true, length=50)
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable=false)
    private String password;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    @Column(nullable=false, unique=true, length=150)
    private String email;

    

    @NotBlank(message = "Full name is required")
    private String fullName;




    /**
     * 0 = Admin
     * 1 = Teacher
     * 2 = Student
     */
    private Integer roleId;

    private Boolean isApproved = false;

    private String createdAt;

    private String parentEmail;

    // Student academic identification details
@Column(name = "zprn", unique = true, length = 50)
private String zprn;

@Column(name = "department", length = 100)
private String department;

@Column(name = "admission_academic_year", length = 20)
private String admissionAcademicYear;

@Column(name = "requested_study_year", length = 30)
private String requestedStudyYear;

@Column(name = "requested_division", length = 20)
private String requestedDivision;

@Column(name = "assigned_division", length = 20)
private String assignedDivision;
    // Current class assigned to the student by admin/teacher
    private String classId;


    // Student face registration details
@Column(name = "profile_image_path", length = 500)
private String profileImagePath;

@Lob
@Column(name = "face_embedding_encrypted", columnDefinition = "LONGTEXT")
private String faceEmbeddingEncrypted;

    @PrePersist
    public void ensureId() { if (id == null || id.isBlank()) id = java.util.UUID.randomUUID().toString(); }

    // =========================
    // Constructors
    // =========================

    public User() {
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public User(String username,
                String password,
                String email,
                String fullName,
                Integer roleId) {

        this();

        this.username = username;
        this.password = password;
        this.email = email;
        this.fullName = fullName;
        this.roleId = roleId;
    }

    // =========================
    // Getters and Setters
    // =========================

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getRoleId() {
        return roleId;
    }

    public void setRoleId(Integer roleId) {
        this.roleId = roleId;
    }

    public Boolean getIsApproved() {
        return isApproved;
    }

    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getParentEmail() {
        return parentEmail;
    }

    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }

    // =========================
    // Helper Methods
    // =========================

    public boolean isAdmin() {
        return roleId != null && roleId == 0;
    }

    public boolean isTeacher() {
        return roleId != null && roleId == 1;
    }

    public boolean isStudent() {
        return roleId != null && roleId == 2;
    }

    public String getClassId() {
    return classId;
}

    public void setClassId(String classId) {
        this.classId = classId;
    }


    public String getProfileImagePath() {
    return profileImagePath;
}

public void setProfileImagePath(String profileImagePath) {
    this.profileImagePath = profileImagePath;
}

@JsonIgnore
public String getFaceEmbeddingEncrypted() {
    return faceEmbeddingEncrypted;
}

@JsonIgnore
public void setFaceEmbeddingEncrypted(String faceEmbeddingEncrypted) {
    this.faceEmbeddingEncrypted = faceEmbeddingEncrypted;
}

public String getZprn() {
    return zprn;
}

public void setZprn(String zprn) {
    this.zprn = zprn;
}

public String getDepartment() {
    return department;
}

public void setDepartment(String department) {
    this.department = department;
}

public String getAdmissionAcademicYear() {
    return admissionAcademicYear;
}

public void setAdmissionAcademicYear(String admissionAcademicYear) {
    this.admissionAcademicYear = admissionAcademicYear;
}

public String getRequestedStudyYear() {
    return requestedStudyYear;
}

public void setRequestedStudyYear(String requestedStudyYear) {
    this.requestedStudyYear = requestedStudyYear;
}

public String getRequestedDivision() {
    return requestedDivision;
}

public void setRequestedDivision(String requestedDivision) {
    this.requestedDivision = requestedDivision;
}

public String getAssignedDivision() {
    return assignedDivision;
}

public void setAssignedDivision(String assignedDivision) {
    this.assignedDivision = assignedDivision;
}
}