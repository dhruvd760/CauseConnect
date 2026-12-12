package com.happytails.portal.entity;

import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "opportunities", indexes = {
        @Index(name = "idx_opp_status", columnList = "status"),
        @Index(name = "idx_opp_category", columnList = "category"),
        @Index(name = "idx_opp_city", columnList = "city"),
        @Index(name = "idx_opp_urgency", columnList = "urgency"),
        @Index(name = "idx_opp_ngo", columnList = "ngo_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ngo_id", nullable = false)
    private NgoProfile ngo;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String title;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OpportunityCategory category;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UrgencyLevel urgency = UrgencyLevel.NORMAL;

    @Column(length = 255)
    private String locationAddress;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String city;

    private Double latitude;

    private Double longitude;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime endDateTime;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime applicationDeadline;

    @Min(1)
    @Column(nullable = false)
    private Integer maxVolunteers;

    @Min(0)
    @Column(nullable = false)
    private Double creditedHours;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OpportunityStatus status = OpportunityStatus.UPCOMING;

    @Column(length = 500)
    private String bannerImageUrl;

    @Column(length = 500)
    private String requirements;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
