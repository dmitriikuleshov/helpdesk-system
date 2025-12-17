package com.example.helpdesk.domain.constants;



public final class RoleConstants {

    private RoleConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    public static final String CUSTOMER = "customer";
    public static final String AGENT = "agent";
    public static final String ADMIN = "admin";

    public static boolean isAdministrativeRole(String roleName) {
        return AGENT.equals(roleName) || ADMIN.equals(roleName);
    }
}

