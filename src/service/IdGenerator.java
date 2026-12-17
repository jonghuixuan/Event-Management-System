package service;
import java.util.List;

public class IdGenerator {
    
    // Prefix constants
    private static final int ATTENDEE_PREFIX = 10000;
    private static final int SPEAKER_PREFIX = 50000;
    private static final int ORGANIZER_PREFIX = 90000;
    private static final int EVENT_PREFIX = 20000;
    private static final int SESSION_PREFIX = 30000;
    private static final int TICKET_CLASS_PREFIX = 40000;
    private static final int TICKET_PREFIX = 60000;
    
    public static int generateId(List<Integer> existingIds, int prefix) {
        int maxId = prefix;
        for (int id : existingIds) {
            if (id > maxId) {
                maxId = id;
            }
        }
        return maxId + 1;
    }
    
    /**
     * Generate next Attendee ID (format: 10001, 10002, etc.)
     */
    public static int generateAttendeeId(List<Integer> existingAttendeeIds) {
        return generateId(existingAttendeeIds, ATTENDEE_PREFIX);
    }
    
    /**
     * Generate next Speaker ID (format: 50001, 50002, etc.)
     */
    public static int generateSpeakerId(List<Integer> existingSpeakerIds) {
        return generateId(existingSpeakerIds, SPEAKER_PREFIX);
    }
    
    /**
     * Generate next Organizer ID (format: 90001, 90002, etc.)
     */
    public static int generateOrganizerId(List<Integer> existingOrganizerIds) {
        return generateId(existingOrganizerIds, ORGANIZER_PREFIX);
    }
    
    /**
     * Generate next Event ID (format: 20001, 20002, etc.)
     */
    public static int generateEventId(List<Integer> existingEventIds) {
        return generateId(existingEventIds, EVENT_PREFIX);
    }
    
    /**
     * Generate next Session ID (format: 30001, 30002, etc.)
     */
    public static int generateSessionId(List<Integer> existingSessionIds) {
        return generateId(existingSessionIds, SESSION_PREFIX);
    }
    
    /**
     * Generate next TicketClass ID (format: 40001, 40002, etc.)
     */
    public static int generateTicketClassId(List<Integer> existingClassIds) {
        return generateId(existingClassIds, TICKET_CLASS_PREFIX);
    }
    
    /**
     * Generate next Ticket ID (format: 60001, 60002, etc.)
     */
    public static int generateTicketId(List<Integer> existingTicketIds) {
        return generateId(existingTicketIds, TICKET_PREFIX);
    }
    
    // Getters for prefixes (for validation)
    public static int getAttendeePrefix() { return ATTENDEE_PREFIX; }
    public static int getSpeakerPrefix() { return SPEAKER_PREFIX; }
    public static int getOrganizerPrefix() { return ORGANIZER_PREFIX; }
    public static int getEventPrefix() { return EVENT_PREFIX; }
    public static int getSessionPrefix() { return SESSION_PREFIX; }
    public static int getTicketClassPrefix() { return TICKET_CLASS_PREFIX; }
    public static int getTicketPrefix() { return TICKET_PREFIX; }
    
    /**
     * Validate if an ID belongs to a specific type
     */
    public static boolean isAttendeeId(int id) {
        return id >= ATTENDEE_PREFIX && id < SPEAKER_PREFIX;
    }
    
    public static boolean isSpeakerId(int id) {
        return id >= SPEAKER_PREFIX && id < ORGANIZER_PREFIX;
    }
    
    public static boolean isOrganizerId(int id) {
        return id >= ORGANIZER_PREFIX && id < ORGANIZER_PREFIX + 10000;
    }
    
    public static boolean isEventId(int id) {
        return id >= EVENT_PREFIX && id < SESSION_PREFIX;
    }
    
    public static boolean isSessionId(int id) {
        return id >= SESSION_PREFIX && id < TICKET_CLASS_PREFIX;
    }
    
    public static boolean isTicketClassId(int id) {
        return id >= TICKET_CLASS_PREFIX && id < TICKET_PREFIX;
    }
    
    public static boolean isTicketId(int id) {
        return id >= TICKET_PREFIX && id < TICKET_PREFIX + 10000;
    }
}