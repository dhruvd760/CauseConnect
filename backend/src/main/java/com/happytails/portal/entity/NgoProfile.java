package com.happytails.portal.entity;

import com.happytails.portal.entity.enums.NgoVerificationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "ngo_profiles", indexes = {
        @Index(name = "idx_ngo_reg_number", columnList = "registrationNumber", unique = true),
        @Index(name = "idx_ngo_city", columnList = "city"),
        @Index(name = "idx_ngo_verified", columnList = "verified")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NgoProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 180)
    private String organizationName;

    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    private String registrationNumber;

    @Column(length = 500)
    private String missionStatement;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Email
    @NotBlank
    @Column(nullable = false, length = 180)
    private String contactEmail;

    @Column(length = 30)
    private String contactPhone;

    @Column(length = 255)
    private String websiteUrl;

    @Column(length = 500)
    private String logoUrl;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    private Double latitude;

    private Double longitude;

    @Column(nullable = false)
    @Builder.Default
    private Boolean verified = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NgoVerificationStatus verificationStatus = NgoVerificationStatus.PENDING;

    @Column(length = 500)
    private String rejectionReason;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_user_id", nullable = false, unique = true)
    private User adminUser;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
