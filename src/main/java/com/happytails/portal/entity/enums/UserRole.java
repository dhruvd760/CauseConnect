package com.happytails.portal.entity.enums;

public enum UserRole {
    VOLUNTEER,
    NGO_ADMIN,
    CITIZEN;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
