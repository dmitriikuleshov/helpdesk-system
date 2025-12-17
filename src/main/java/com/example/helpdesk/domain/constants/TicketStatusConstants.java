package com.example.helpdesk.domain.constants;

public final class TicketStatusConstants {
    
    private TicketStatusConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    public static final String OPEN = "open";
    public static final String IN_PROGRESS = "in_progress";
    public static final String ON_HOLD = "on_hold";
    public static final String RESOLVED = "resolved";
    public static final String CLOSED = "closed";

}

