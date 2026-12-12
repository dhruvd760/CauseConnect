package com.happytails.portal.dto.ngo;

public record NgoSummaryDto(
    Long id,
    String organizationName,
    String city,
    String logoUrl,
    boolean verified
) {
}
