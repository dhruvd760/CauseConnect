package com.happytails.portal.service;

import com.happytails.portal.dto.response.PublicStatsResponse;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.Role;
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
    public PublicStatsResponse getPublicStats() {
        long totalVolunteers = userRepository.countByRole(Role.VOLUNTEER);
        long verifiedNgos = ngoProfileRepository.countByVerifiedTrue();
        long completedInitiatives = opportunityRepository.countByStatus(OpportunityStatus.COMPLETED);
        Double hours = participationRecordRepository.sumAllCompletedHours();
        return new PublicStatsResponse(
                totalVolunteers,
                verifiedNgos,
                completedInitiatives,
                hours != null ? hours : 0.0
        );
    }
}
