package com.happytails.portal.entity;

import com.happytails.portal.entity.enums.RescueCaseStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "rescue_cases", indexes = {
        @Index(name = "idx_case_status", columnList = "status"),
        @Index(name = "idx_case_city", columnList = "city"),
        @Index(name = "idx_case_urgency", columnList = "urgency")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RescueCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    @NotBlank
    @Column(nullable = false, length = 80)
    private String animalType;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String locationAddress;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String city;

    private Double latitude;

    private Double longitude;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String contactName;

    @NotBlank
    @Column(nullable = false, length = 30)
    private String contactPhone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UrgencyLevel urgency = UrgencyLevel.HIGH;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RescueCaseStatus status = RescueCaseStatus.REPORTED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_ngo_id")
    private NgoProfile assignedNgo;

    @Column(length = 500)
    private String imageUrl;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
