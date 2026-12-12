package com.happytails.portal.entity.enums;

public enum ImpactTier {
    NEWCOMER,
    COMMUNITY_HERO,
    GUARDIAN_ANGEL;

    public static ImpactTier fromHours(double totalHours) {
        if (totalHours >= 50.0) {
            return GUARDIAN_ANGEL;
        }
        if (totalHours >= 10.0) {
            return COMMUNITY_HERO;
        }
        return NEWCOMER;
    }
}
