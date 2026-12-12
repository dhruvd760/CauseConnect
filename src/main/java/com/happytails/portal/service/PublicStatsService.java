package com.happytails.portal.service;

import com.happytails.portal.dto.dashboard.PlatformStatsResponse;
import com.happytails.portal.entity.enums.AttendanceStatus;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.repository.NgoProfileRepository;
import com.happytails.portal.repository.OpportunityRepository;
import com.happytails.portal.repository.ParticipationRecordRepository;
import com.happytails.portal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PublicStatsService {

    private final UserRepository userRepository;
    private final NgoProfileRepository ngoProfileRepository;
    private final OpportunityRepository opportunityRepository;
    private final ParticipationRecordRepository participationRecordRepository;

    @Transactional(readOnly = true)
    public PlatformStatsResponse getPlatformStats() {
        long totalVolunteers = userRepository.countByRole(UserRole.VOLUNTEER);
        long verifiedNgos = ngoProfileRepository.countByVerifiedTrue();
        long completedInitiatives = opportunityRepository.countByStatus(OpportunityStatus.COMPLETED);
        Double totalHours = participationRecordRepository.sumTotalHoursByStatus(AttendanceStatus.COMPLETED);

        return new PlatformStatsResponse(
            totalVolunteers,
            verifiedNgos,
            completedInitiatives,
            totalHours != null ? totalHours : 0.0
        );
    }
}
