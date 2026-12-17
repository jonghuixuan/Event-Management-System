package service;

import model.*;
import enums.Enums.*;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

public class EventManagementService {
    private UserManager userManager;
    private List<Event> events;
    private List<Ticket> tickets;
    private List<TicketClass> ticketClasses;
    private List<Session> sessions;
    
    // File Paths
    private static final String EVENTS_FILE = "events.txt";
    private static final String TICKETS_FILE = "tickets.txt";
    private static final String TICKET_CLASSES_FILE = "ticket_classes.txt";
    private static final String SESSIONS_FILE = "sessions.txt";
    private static final String ATTENDEES_DIR = "attendees/";
    
    // Constructor
    public EventManagementService(){
        this.userManager = null;
        this.events = new ArrayList<>();
        this.tickets = new ArrayList<>();
        this.ticketClasses = new ArrayList<>();
        this.sessions = new ArrayList<>();
        
        createAttendeeDir();

        loadAllData();
    }

    // Add setter method
    public void setUserManager(UserManager userManager){
        this.userManager = userManager;
    }


    private void createAttendeeDir(){
        java.io.File dir = new java.io.File(ATTENDEES_DIR);
        if(!dir.exists()){
            dir.mkdirs();
        }
    }

    // --- ATTENDEE LIST METHODS ---
    // Get Filename for event's attendee list
    private String getAttendeeFilename(int eventId){
        return ATTENDEES_DIR + eventId + "_attendees.txt";
    }

    public String getAttendeeFilePath(int eventId) {
        return getAttendeeFilename(eventId);
    }

    public List<String[]> getAttendeesForEvent(int eventId) {
        String filename = getAttendeeFilename(eventId);
        System.out.println("=== INSIDE SERVICE ===");
        System.out.println("Looking for file: " + filename);
        
        List<String> lines = FileStorage.readFromFile(filename, line -> line);
        System.out.println("Lines read from file: " + lines.size());
        
        List<String[]> attendees = new ArrayList<>();
        
        for (String line : lines) {
            System.out.println("Processing line: " + line);
            String[] parts = line.split("\\|", -1);
            System.out.println("  Parts length: " + parts.length);
            if (parts.length >= 5) {
                attendees.add(parts);
                System.out.println("  ✅ Added attendee: " + parts[2] + " (User ID: " + parts[0] + ", Attendee ID: " + parts[1] + ", Tickets: " + (parts.length > 5 ? parts[5] : "1") + ")");
            } else {
                System.out.println("  ⚠️ Skipping invalid line: " + line);
            }
        }
        System.out.println("Total attendees found: " + attendees.size());
        return attendees;
    }

    // Register an attendee for an event (when ticket is purchased)
    public void registerAttendeeForEvent(int eventId, int attendeeId, String name, String email, String phone, int ticketId){
        String filename = getAttendeeFilename(eventId);
    
        // Get current user ID
        User currentUser = userManager.getCurrentUser();
        int userId = (currentUser != null) ? currentUser.getId() : attendeeId;
        
        // Read existing attendees
        List<String> existingAttendees = FileStorage.readFromFile(filename, line -> line);
        boolean alreadyExists = false;
        int existingIndex = -1;
        String existingLine = "";
        
        // Check if attendee already exists
        for (int i = 0; i < existingAttendees.size(); i++) {
            String line = existingAttendees.get(i);
            String[] parts = line.split("\\|", -1);
            if (parts.length >= 2 && Integer.parseInt(parts[1]) == attendeeId) {
                alreadyExists = true;
                existingIndex = i;
                existingLine = line;
                break;
            }
        }
        
        if (alreadyExists) {
            String[] parts = existingLine.split("\\|", -1);
            int currentTicketCount = parts.length > 5 ? Integer.parseInt(parts[5]) : 1;
            String existingTicketIds = parts.length > 6 ? parts[6] : "";
            
            // Check if this ticket ID is already recorded
            if (existingTicketIds.contains(String.valueOf(ticketId))) {
                System.out.println("WARNING: Ticket ID " + ticketId + " already registered for this attendee! Skipping...");
                return;
            }
            
            int newTicketCount = currentTicketCount + 1;
            String newTicketIds = existingTicketIds.isEmpty() ? String.valueOf(ticketId) : existingTicketIds + "," + ticketId;
            
            String updatedLine = parts[0] + "|" + parts[1] + "|" + parts[2] + "|" + parts[3] + "|" + parts[4] + "|" + newTicketCount + "|" + newTicketIds;
            existingAttendees.set(existingIndex, updatedLine);
            FileStorage.writeToFile(filename, existingAttendees, line -> line);
            System.out.println("Updated attendee " + attendeeId + " - ticket count: " + currentTicketCount + " -> " + newTicketCount);
            System.out.println("Ticket IDs: " + existingTicketIds + " -> " + newTicketIds);
        } else {
            String attendeeLine = userId + "|" + attendeeId + "|" + name + "|" + email + "|" + phone + "|1|" + ticketId;
            FileStorage.appendToFile(filename, attendeeLine);
            System.out.println("Added new attendee to event " + eventId + ": " + attendeeLine);
        }
    }

    // Remove an attendee from event's attendee list
    public boolean removeAttendeeFromEvent(int eventId, int attendeeId){
        try {
            String filename = getAttendeeFilename(eventId);
            List<String> attendees = FileStorage.readFromFile(filename, line -> line);
            
            // Find and remove the line containing this attendeeId
            boolean removed = attendees.removeIf(line -> {
                String[] parts = line.split("\\|");
                return parts.length >= 2 && Integer.parseInt(parts[1]) == attendeeId;
            });
            
            if (removed) {
                FileStorage.writeToFile(filename, attendees, line -> line);
                System.out.println("Removed attendee " + attendeeId + " from event " + eventId);
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if attendee is registered for event
    public boolean isAttendeeRegistered(int eventId, int attendeeId){
        String filename = getAttendeeFilename(eventId);
        List<String> attendees = FileStorage.readFromFile(filename, line -> line);
        
        // Check by attendeeId (the second field)
        return attendees.stream().anyMatch(line -> {
            String[] parts = line.split("\\|");
            return parts.length >= 2 && Integer.parseInt(parts[1]) == attendeeId;
        });
    }

    // Get attendee count for an event
    public int getAttendeeCount(int eventId){
        String filename = getAttendeeFilename(eventId);
        List<String> attendees = FileStorage.readFromFile(filename, line -> line);
        return attendees.size();
    }

    public List<Ticket> getTicketsByAttendeeAndEvent(int attendeeId, int eventId) {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (ticket.getAttendeeId() == attendeeId && ticket.getEventId() == eventId) {
                result.add(ticket);
            }
        }
        return result;
    }
    
    // ----- DATA LOADING METHODS -----
    private void loadAllData(){
        // Load events from file
        events = FileStorage.readFromFile(EVENTS_FILE, Event::fromFileString);
        
        // Load ticket classes from file
        ticketClasses = FileStorage.readFromFile(TICKET_CLASSES_FILE, TicketClass::fromFileString);

        // Load sessions from file
        sessions = FileStorage.readFromFile(SESSIONS_FILE, Session::fromFileString);
        
        // REMOVE DUPLICATES - Keep only the most recent or merge them
        Map<String, TicketClass> uniqueClasses = new HashMap<>();
        for (TicketClass tc : ticketClasses) {
            String key = tc.getEventId() + "_" + tc.getType().name();
            if (!uniqueClasses.containsKey(key)) {
                uniqueClasses.put(key, tc);
            } else {
                System.out.println("Removing duplicate ticket class: Event " + tc.getEventId() + ", Type " + tc.getType());
            }
        }
        ticketClasses = new ArrayList<>(uniqueClasses.values());
        
        // IMPORTANT: Link ticket classes to events
        for (Event event : events) {
            List<TicketClass> eventClasses = new ArrayList<>();
            for (TicketClass tc : ticketClasses) {
                if (tc.getEventId() == event.getEventId()) {
                    eventClasses.add(tc);
                }
            }
            event.setTicketClasses(eventClasses);
        }
        
        // Load tickets from file
        tickets = FileStorage.readFromFile(TICKETS_FILE, Ticket::fromFileString);
                
        // Save cleaned data back to file
        saveAllData();

        // Debug: Print loaded events
        System.out.println("=== LOADED EVENTS ===");
        System.out.println("Total events loaded: " + events.size());
        for (Event event : events) {
            System.out.println("Event: " + event.getEventName() + " | Status: " + event.getStatus());
            List<TicketClass> classes = event.getTicketClasses();
            for (TicketClass tc : classes) {
                System.out.println("  " + tc.getType() + ": Max=" + tc.getMaxQuantity() + ", Sold=" + tc.getSoldCount());
            }
        }
    }
    
    private void saveAllData(){
        FileStorage.writeToFile(EVENTS_FILE, events, Event::toFileString);
        FileStorage.writeToFile(TICKETS_FILE, tickets, Ticket::toFileString);
        FileStorage.writeToFile(TICKET_CLASSES_FILE, ticketClasses, TicketClass::toFileString);
        FileStorage.writeToFile(SESSIONS_FILE, sessions, Session::toFileString);
    }
    
    // ----- ID GENERATION -----
    private int generateEventId(){
        List<Integer> existingIds = events.stream()
        .map(Event::getEventId)
        .collect(Collectors.toList());
        return IdGenerator.generateEventId(existingIds);  // 20001, 20002, etc.
    }
    
    private int generateTicketId(){
        List<Integer> existingIds = tickets.stream()
        .map(Ticket::getTicketId)
        .collect(Collectors.toList());
        return IdGenerator.generateTicketId(existingIds);  // 60001, 60002, etc.
    }
    
    private int generateClassId(){
        List<Integer> existingIds = ticketClasses.stream()
        .map(TicketClass::getClassId)
        .collect(Collectors.toList());
        return IdGenerator.generateTicketClassId(existingIds);  // 40001, 40002, etc.
    }
    
    private String generateBookingId(int eventId, int ticketId){
        return "BKG-" + eventId + "-" + ticketId;
    }
    
    // ----- Event Methods -----
    public Event createEventWithQuantities(int organizerId, String name, String description, 
                        String eventType, LocalDateTime start, LocalDateTime end, 
                        String venue, int capacity, int vipQty, 
                        int earlyBirdQty, int standardQty) {
        EventType type = EventType.fromString(eventType);
        int eventId = generateEventId();
        Event event = new Event(eventId, name, description, type, start, end, venue, capacity, organizerId);
        events.add(event);

        createTicketClassesWithQuantities(eventId, vipQty, earlyBirdQty, standardQty);
        event.publish();

        saveAllData();
        // Verify ticket classes were created
        List<TicketClass> verifyClasses = getTicketClassesForEvent(eventId);
        System.out.println("Created event with " + verifyClasses.size() + " ticket classes");
        for (TicketClass tc : verifyClasses) {
            System.out.println("  " + tc.getType() + ": Max=" + tc.getMaxQuantity());
        }

        return event;
    }

    private void createTicketClassesWithQuantities(int eventId, int vipQty, int earlyBirdQty, int standardQty){
        // Check if ticket classes already exist for this event
        boolean alreadyExists = ticketClasses.stream().anyMatch(tc -> tc.getEventId() == eventId);
        if (alreadyExists) {
            System.out.println("Ticket classes already exist for event " + eventId + ", skipping creation");
            return;
        }
        
        // Create VIP ticket class with custom quantity
        TicketClass vip = new TicketClass(
            generateClassId(),
            eventId,
            TicketClassType.VIP,
            TicketClassType.VIP.getBasePrice(),
            vipQty,
            0,
            true
        );
        ticketClasses.add(vip);
        
        // Create Early Bird ticket class with custom quantity
        TicketClass earlyBird = new TicketClass(
            generateClassId(),
            eventId,
            TicketClassType.EARLY_BIRD,
            TicketClassType.EARLY_BIRD.getBasePrice(),
            earlyBirdQty,
            0,
            true
        );
        ticketClasses.add(earlyBird);
        
        // Create Standard ticket class with custom quantity
        TicketClass standard = new TicketClass(
            generateClassId(),
            eventId,
            TicketClassType.STANDARD,
            TicketClassType.STANDARD.getBasePrice(),
            standardQty,
            0,
            true
        );
        ticketClasses.add(standard);
        saveAllData();
    }
    
    public List<Event> getEventsByOrganizer(int organizerId) {
        return events.stream()
                .filter(e -> e.getOrganizerId() == organizerId)
                .collect(Collectors.toList());
    }

    public List<Event> getEventsByAttendee(int attendeeId) {
        updateCompletedEvents();
        List<Event> registeredEvents = new ArrayList<>();
    
        // Get all events that have this attendee registered
        for (Event event : events) {
            boolean isRegistered = isAttendeeRegistered(event.getEventId(), attendeeId);
            System.out.println("Event: " + event.getEventName() + " - Registered: " + isRegistered);
            if (isRegistered) {
                registeredEvents.add(event);
            }
        }
        System.out.println("Total registered events: " + registeredEvents.size());
        return registeredEvents;
    }
    
    public Event getEventById(int eventId){
        return events.stream()
                .filter(e -> e.getEventId() == eventId)
                .findFirst()
                .orElse(null);
    }

    public List<Event> getPublishedEvents(){
        // Force reload events from file
        List<Event> allEvents = FileStorage.readFromFile(EVENTS_FILE, Event::fromFileString);
        
        List<Event> published = allEvents.stream()
            .filter(e -> "PUBLISHED".equals(e.getStatus()))
            .collect(Collectors.toList());
        
        // Refresh ticket classes for each event
        List<TicketClass> allClasses = FileStorage.readFromFile(TICKET_CLASSES_FILE, TicketClass::fromFileString);
        
        for (Event event : published) {
            List<TicketClass> eventClasses = allClasses.stream()
                .filter(tc -> tc.getEventId() == event.getEventId())
                .collect(Collectors.toList());
            event.setTicketClasses(eventClasses);
            
            // Update sold count from ticket classes
            int totalSold = eventClasses.stream().mapToInt(TicketClass::getSoldCount).sum();
            event.setTicketsSold(totalSold);
            
            System.out.println("Event: " + event.getEventName() + ", Tickets Sold: " + totalSold);
        }
        
        // Update the in-memory events list
        this.events = allEvents;
        
        System.out.println("getPublishedEvents() returned: " + published.size() + " events");
        return published;
    }

    public List<Event> getAllEventsForOrganizer() {
        updateCompletedEvents();
        List<Event> allEvents = new ArrayList<>(events);
        
        // Refresh ticket classes for each event
        for (Event event : allEvents) {
            List<TicketClass> freshClasses = getTicketClassesForEvent(event.getEventId());
            event.setTicketClasses(freshClasses);
        }
        
        return allEvents;
    }

    public List<Session> getSessionsForSpeaker(int speakerId) {
        List<Session> speakerSessions = new ArrayList<>();
        
        for (Session session : sessions) {
            if (session.getSpeakerIds().contains(speakerId)) {
                speakerSessions.add(session);
            }
        }
        
        return speakerSessions;
    }

    public List<Event> getEventsBySpeaker(int speakerId) {
        List<Event> speakerEvents = new ArrayList<>();
    
        // Get all sessions for this speaker
        List<Session> speakerSessions = getSessionsForSpeaker(speakerId);
        
        // Get unique event IDs from these sessions
        java.util.Set<Integer> eventIds = new java.util.HashSet<>();
        for (Session session : speakerSessions) {
            eventIds.add(session.getEventId());
        }
        
        // Get the events
        for (int eventId : eventIds) {
            Event event = getEventById(eventId);
            if (event != null) {
                speakerEvents.add(event);
            }
        }
        
        return speakerEvents;
    }

    public void deleteEvent(int eventId){
        events.removeIf(e -> e.getEventId() == eventId);
        
        // Delete attendee file for this event
        String filename = getAttendeeFilename(eventId);
        FileStorage.deleteFile(filename);
        
        saveAllData();
    }

    public void deleteSession(int sessionId) {
        try {
            // Read all sessions from file using FileStorage
            List<Session> allSessions = FileStorage.readFromFile(SESSIONS_FILE, Session::fromFileString);
            
            // Remove the session with matching ID
            boolean removed = allSessions.removeIf(session -> session.getSessionId() == sessionId);
            
            if (removed) {
                // Write updated sessions list back to file using FileStorage
                FileStorage.writeToFile(SESSIONS_FILE, allSessions, Session::toFileString);
                System.out.println("Successfully deleted session: " + sessionId);
            } else {
                System.out.println("Session not found with ID: " + sessionId);
                throw new RuntimeException("Session not found with ID: " + sessionId);
            }
            
        } catch (Exception e) {
            System.err.println("Error deleting session: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to delete session: " + e.getMessage(), e);
        }
    }

    public void updateEvent(Event updatedEvent) {
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).getEventId() == updatedEvent.getEventId()) {
                events.set(i, updatedEvent);
                
                // ALSO update the ticketClasses reference in the event
                List<TicketClass> freshTicketClasses = getTicketClassesForEvent(updatedEvent.getEventId());
                updatedEvent.setTicketClasses(freshTicketClasses);
                
                saveAllData();
                return;
            }
        }
    }

    public void updateSession(Session session) {
        try {
            // Read all sessions from file
            List<Session> allSessions = FileStorage.readFromFile(SESSIONS_FILE, Session::fromFileString);
            
            boolean found = false;
            for (int i = 0; i < allSessions.size(); i++) {
                Session existingSession = allSessions.get(i);
                if (existingSession.getSessionId() == session.getSessionId()) {
                    allSessions.set(i, session);
                    found = true;
                    break;
                }
            }
            
            if (found) {
                FileStorage.writeToFile(SESSIONS_FILE, allSessions, Session::toFileString);
                // Also update in-memory list
                for (int i = 0; i < sessions.size(); i++) {
                    if (sessions.get(i).getSessionId() == session.getSessionId()) {
                        sessions.set(i, session);
                        break;
                    }
                }
                System.out.println("Successfully updated session: " + session.getSessionId());
            } else {
                System.out.println("Session not found with ID: " + session.getSessionId());
            }
            
        } catch (Exception e) {
            System.err.println("Error updating session: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to update session: " + e.getMessage(), e);
        }
    }
    
    // ----- Ticket Methods -----
    public Ticket purchaseTicket(int attendeeId, int eventId, String ticketClassName, String attendeeName, String attendeeEmail, String attendeePhone) {
        System.out.println("=== PURCHASE TICKET START ===");
        System.out.println("Attendee ID: " + attendeeId);
        System.out.println("Event ID: " + eventId);
        System.out.println("Ticket Class: " + ticketClassName);
        
        // Find Event
        Event event = getEventById(eventId);
        if(event == null){
            throw new IllegalArgumentException("Event not found");
        }

        if (isEventSoldOut(eventId)) {
            throw new IllegalStateException("Event is sold out! No tickets available for any ticket class.");
        }
        
        // Find ticket class by name
        TicketClass ticketClass = getTicketClassByType(eventId, ticketClassName);
        if(ticketClass == null || !ticketClass.isAvailable()){
            // ✅ Enhanced error message
            if (ticketClass != null && ticketClass.getAvailableCount() <= 0) {
                throw new IllegalStateException(ticketClass.getType().getDisplayName() + " tickets are sold out!");
            }
            throw new IllegalStateException("Ticket class not available");        
        }
        
        // Create Ticket - FIRST generate the ticketId
        int ticketId = generateTicketId();
        String bookingId = generateBookingId(eventId, ticketId);
        
        // Check for duplicate AFTER we have the ticketId
        if (hasDuplicateTicket(attendeeId, eventId, bookingId)) {
            System.out.println("WARNING: Duplicate ticket detected! Skipping...");
            return null;
        }
        
        TicketClassType classType = ticketClass.getType();
        Ticket ticket = new Ticket(ticketId, bookingId, attendeeId, eventId, ticketClass.getClassId(), classType, ticketClass.getPrice());

        // Generate a unique seat number for this ticket
        String seatNumber = generateSeatNumber(eventId, ticketId);
        ticket.setSeatNumber(seatNumber);

        // Mark as paid
        ticket.markAsPaid(PaymentMethod.CARD);
        
        // Update ticket class sold count
        int beforeSold = ticketClass.getSoldCount();
        ticketClass.sellTicket();
        int afterSold = ticketClass.getSoldCount();
        System.out.println("Ticket class sold count: " + beforeSold + " -> " + afterSold);

        saveAllData();

        // Force reload ticket classes to verify
        List<TicketClass> verifyClasses = getTicketClassesForEvent(eventId);
        for (TicketClass tc : verifyClasses) {
            if (tc.getClassId() == ticketClass.getClassId()) {
                System.out.println("VERIFICATION: " + tc.getType() + " sold count = " + tc.getSoldCount());
            }
        }
        
        // Update event's ticketsSold count
        int beforeEventSold = event.getTicketsSold();
        event.setTicketsSold(event.getTicketsSold() + 1);
        int afterEventSold = event.getTicketsSold();
        System.out.println("Event tickets sold: " + beforeEventSold + " -> " + afterEventSold);
        
        // Add to attendee's ticket list
        Attendee attendee = userManager.findAttendeeById(attendeeId);
        if(attendee != null){
            attendee.addTicket(ticketId);
            userManager.saveUsersToFile();
        }

        // Register attendee for this event
        System.out.println("Calling registerAttendeeForEvent...");
        registerAttendeeForEvent(eventId, attendeeId, attendeeName, attendeeEmail, attendeePhone, ticketId);
        
        // Add to tickets list and save
        tickets.add(ticket);
        saveAllData();

        System.out.println("Ticket purchased successfully! Ticket ID: " + ticketId);
        System.out.println("=== PURCHASE TICKET END ===");
        
        return ticket;
    }

    public int getTotalAvailableTickets(int eventId) {
        List<TicketClass> classes = getTicketClassesForEvent(eventId);
        int totalAvailable = 0;
        for (TicketClass tc : classes) {
            totalAvailable += tc.getAvailableCount();
        }
        return totalAvailable;
    }

    public boolean isTicketTypeAvailable(int eventId, String ticketClassName) {
        TicketClass ticketClass = getTicketClassByType(eventId, ticketClassName);
        return ticketClass != null && ticketClass.isAvailable();
    }

    // Add this method to EventManagementService
    public boolean hasDuplicateTicket(int attendeeId, int eventId, String bookingId) {
        for (Ticket ticket : tickets) {
            if (ticket.getAttendeeId() == attendeeId && 
                ticket.getEventId() == eventId && 
                ticket.getBookingId().equals(bookingId)) {
                return true;
            }
        }
        return false;
    }
    
    private String generateSeatNumber(int eventId, int ticketId) {
        List<Ticket> eventTickets = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (ticket.getEventId() == eventId) {
                eventTickets.add(ticket);
            }
        }
        
        int seatNumber = eventTickets.size() + 1;
        
        // Calculate row and column
        int seatsPerRow = 10;
        int rowNum = (seatNumber - 1) / seatsPerRow + 1;
        int column = (seatNumber - 1) % seatsPerRow + 1;
        
        // Convert row number to letter (A=1, B=2, C=3, etc.)
        char rowLetter = (char) ('A' + rowNum - 1);
        
        return String.format("%s-%02d", rowLetter, column);
    }

    // To cancel registration
    public boolean cancelRegistration(int attendeeId, int eventId) {
        System.out.println("=== CANCEL REGISTRATION CALLED ===");
        System.out.println("Attendee ID: " + attendeeId + ", Event ID: " + eventId);
        
        if (isAttendeeCheckedIn(attendeeId, eventId)) {
            System.out.println("Cannot cancel - attendee already checked in");
            return false;
        }
    
        // Find ALL tickets for this attendee and event
        List<Ticket> ticketsToRemove = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (ticket.getAttendeeId() == attendeeId && ticket.getEventId() == eventId) {
                ticketsToRemove.add(ticket);
            }
        }
        
        System.out.println("Found " + ticketsToRemove.size() + " tickets to remove");
        
        if (ticketsToRemove.isEmpty()) {
            System.out.println("ERROR: No tickets found for attendee " + attendeeId + " and event " + eventId);
            return false;
        }
        
        // Cancel each ticket
        for (Ticket ticket : ticketsToRemove) {
            boolean cancelled = ticket.cancel();
            if (!cancelled) {
                System.out.println("ERROR: Could not cancel ticket. Current status: " + ticket.getStatus());
                return false;
            }
            tickets.remove(ticket);
            
            // Update ticket class sold count (decrease by 1 for each ticket)
            for (TicketClass tc : ticketClasses) {
                if (tc.getClassId() == ticket.getClassId()) {
                    int currentSold = tc.getSoldCount();
                    int newSold = currentSold - 1;
                    tc.setSoldCount(newSold);
                    System.out.println("Updated ticket class " + tc.getType() + " sold count from " + currentSold + " to " + (currentSold - 1));
                    break;
                }
            }
        }
        
        // Remove from attendee list file
        removeAttendeeFromEvent(eventId, attendeeId);
        
        // Remove tickets from attendee's ticket list
        Attendee attendee = userManager.findAttendeeById(attendeeId);
        if (attendee != null) {
            for (Ticket ticket : ticketsToRemove) {
                attendee.removeTicket(ticket.getTicketId());
            }
            userManager.saveUsersToFile();
        }
        
        // Update the Event's ticketsSold count
        Event event = getEventById(eventId);
        if (event != null) {
            int oldSold = event.getTicketsSold();
            int newTicketsSold = oldSold - ticketsToRemove.size();
            event.setTicketsSold(newTicketsSold);
            System.out.println("Updated event " + event.getEventName() + " ticketsSold from " + (event.getTicketsSold() + ticketsToRemove.size()) + " to " + newTicketsSold);
        }
        
        saveAllData();
        forceReloadTickets();
        this.ticketClasses = FileStorage.readFromFile(TICKET_CLASSES_FILE, TicketClass::fromFileString);
        this.events = FileStorage.readFromFile(EVENTS_FILE, Event::fromFileString);
        System.out.println("Cancelled " + ticketsToRemove.size() + " registrations successfully!");
        return true;
    }

    public void updateCompletedEvents() {
        LocalDateTime now = LocalDateTime.now();
        boolean updated = false;
        
        for (Event event : events) {
            // Only update if event is PUBLISHED and end time is in the past
            if ("PUBLISHED".equals(event.getStatus()) && event.getEndDateTime().isBefore(now)) {
                event.setCompleted(true);
                event.setStatus("COMPLETED");
                updated = true;
                System.out.println("Event marked as COMPLETED: " + event.getEventName());
            }
        }
        
        if (updated) {
            saveAllData();
        }
    }

    private TicketClass getTicketClassByType(int eventId, String ticketClassName){
        return ticketClasses.stream()
                .filter(tc -> tc.getEventId() == eventId)
                .filter(tc -> tc.getType().getDisplayName().equalsIgnoreCase(ticketClassName) || tc.getType().name().equalsIgnoreCase(ticketClassName))
                .findFirst()
                .orElse(null);
    }
    public void updateTicketClasses(List<TicketClass> updatedClasses) {
        for (TicketClass updatedTc : updatedClasses) {
            for (int i = 0; i < ticketClasses.size(); i++) {
                if (ticketClasses.get(i).getClassId() == updatedTc.getClassId()) {
                    // Update all fields
                    ticketClasses.get(i).setMaxQuantity(updatedTc.getMaxQuantity());
                    ticketClasses.get(i).setPrice(updatedTc.getPrice());
                    ticketClasses.get(i).setActive(updatedTc.isActive());
                    ticketClasses.get(i).setSoldCount(updatedTc.getSoldCount());
                    // Don't change soldCount
                    break;
                }
            }
        }
        saveAllData();
    }

    public void refreshTicketClassesForEvent(int eventId) {
        // Force reload ticket classes from file
        List<TicketClass> allClasses = FileStorage.readFromFile(TICKET_CLASSES_FILE, TicketClass::fromFileString);
        
        // Update the in-memory ticketClasses list
        this.ticketClasses = allClasses;
        
        // Update the specific event's ticket classes
        Event event = getEventById(eventId);
        if (event != null) {
            List<TicketClass> eventClasses = allClasses.stream()
                .filter(tc -> tc.getEventId() == eventId)
                .collect(Collectors.toList());
            event.setTicketClasses(eventClasses);
            
            // Update event's sold count
            int totalSold = eventClasses.stream().mapToInt(TicketClass::getSoldCount).sum();
            event.setTicketsSold(totalSold);
            
            System.out.println("Refreshed ticket classes for event " + event.getEventName() + ": Total sold = " + totalSold);
        }
    }

    public void refreshEventTicketClasses(Event event) {
        List<TicketClass> allClasses = FileStorage.readFromFile(TICKET_CLASSES_FILE, TicketClass::fromFileString);
    
        List<TicketClass> freshClasses = allClasses.stream()
            .filter(tc -> tc.getEventId() == event.getEventId())
            .collect(Collectors.toList());
        
        event.setTicketClasses(freshClasses);
        
        // Update sold count from ticket classes
        int totalSold = 0;
        int totalMax = 0;
        for (TicketClass tc : freshClasses) {
            totalSold += tc.getSoldCount();
            totalMax += tc.getMaxQuantity();
        }
        event.setTicketsSold(totalSold);
        event.setEventCapacity(totalMax);
        
        System.out.println("Refreshed event " + event.getEventName() + ": Sold=" + totalSold + ", Max=" + totalMax);
    }

    public List<TicketClass> getTicketClassesForEvent(int eventId) {
        List<TicketClass> allClasses = FileStorage.readFromFile(TICKET_CLASSES_FILE, TicketClass::fromFileString);
    
        List<TicketClass> result = allClasses.stream()
            .filter(tc -> tc.getEventId() == eventId)
            .collect(Collectors.toList());
        
        System.out.println("Found " + result.size() + " ticket classes for event " + eventId);
        for (TicketClass tc : result) {
            System.out.println("  - " + tc.getType() + ": Max=" + tc.getMaxQuantity() + ", Sold=" + tc.getSoldCount());
        }
        
        return result;
    }

    public boolean checkAvailability(int eventId, String ticketClassType) {
        TicketClass ticketClass = getTicketClassByType(eventId, ticketClassType);
        return ticketClass != null && ticketClass.isAvailable();
    }

    public int getAvailableTicketCount(int eventId) { 
        return ticketClasses.stream()
                .filter(tc -> tc.getEventId() == eventId)
                .mapToInt(TicketClass::getAvailableCount)
                .sum();
    }

    public boolean isEventSoldOut(int eventId) {
        List<TicketClass> classes = getTicketClassesForEvent(eventId);
        int totalAvailable = 0;
        for (TicketClass tc : classes) {
            totalAvailable += tc.getAvailableCount();
        }
        return totalAvailable <= 0;
    }

    public String getSoldOutMessage(int eventId) {
        List<TicketClass> classes = getTicketClassesForEvent(eventId);
        StringBuilder message = new StringBuilder("No tickets available for this event:\n\n");
        for (TicketClass tc : classes) {
            message.append("• ").append(tc.getType().getDisplayName())
                .append(": ").append(tc.getAvailableCount())
                .append(" available\n");
        }
        return message.toString();
    }

    public String getTicketAvailabilitySummary(int eventId) {
        List<TicketClass> classes = getTicketClassesForEvent(eventId);
        StringBuilder sb = new StringBuilder();
        for (TicketClass tc : classes) {
            sb.append(tc.getType().getDisplayName())
            .append(": ").append(tc.getAvailableCount())
            .append(" available\n");
        }
        return sb.toString();
    }

    public Ticket getTicketByAttendeeAndEvent(int attendeeId, int eventId) {
        for (Ticket ticket : tickets) {
            if (ticket.getAttendeeId() == attendeeId && ticket.getEventId() == eventId) {
                return ticket;
            }
        }
        return null;
    }
    
    // ----- Check-in methods -----
    public boolean attendeeCheckIn(int attendeeId, int eventId, String attendanceCode) {
        // First, validate the attendance code
        Event event = getEventById(eventId);
        if (event == null) {
            System.out.println("Event not found");
            return false;
        }
        
        if (!attendanceCode.equals(event.getAttendanceCode())) {
            System.out.println("Invalid attendance code");
            return false;
        }
        
        // Find all tickets for this attendee and event
        List<Ticket> attendeeTickets = getTicketsByAttendeeAndEvent(attendeeId, eventId);
        
        if (attendeeTickets.isEmpty()) {
            System.out.println("No tickets found for attendee");
            return false;
        }
        
        // Check if already checked in
        boolean alrCheckedIn = true;
        for (Ticket ticket : attendeeTickets) {
            if (!ticket.isCheckedIn()) {
                alrCheckedIn = false;
                break;
            }
        }
        
        if (alrCheckedIn) {
            System.out.println("Already checked in");
            return false;
        }
        
        // Check in all tickets
        for (Ticket ticket : attendeeTickets) {
            ticket.checkIn();
        }
        
        saveAllData();
        forceReloadTickets();
        return true;
    }

    // Add method to check if attendee is already checked in
    public boolean isAttendeeCheckedIn(int attendeeId, int eventId) {
        for (Ticket ticket : tickets) {
            if (ticket.getAttendeeId() == attendeeId && 
                ticket.getEventId() == eventId && 
                ticket.isCheckedIn()) {
                return true;
            }
        }
        return false;
    }

    public void checkInAttendee(String bookingId, int organizerId) {
        Ticket ticket = tickets.stream()
                .filter(t -> t.getBookingId().equals(bookingId))
                .findFirst()
                .orElse(null);
        
        if(ticket == null){
            throw new IllegalArgumentException("Ticket not found for booking ID: " + bookingId);
        }
        
        if(ticket.isValidForEntry()){
            ticket.checkIn();
            saveAllData();
            System.out.println("Check-in successful for " + bookingId);
        } else{
            throw new IllegalStateException("Ticket is not valid for check-in. Status: " + ticket.getStatusDisplay());
        }
    }

    public void forceReloadTickets() {
        tickets = FileStorage.readFromFile(TICKETS_FILE, Ticket::fromFileString);
        System.out.println("=== FORCE RELOAD TICKETS ===");
        System.out.println("Total tickets loaded: " + tickets.size());
        for (Ticket ticket : tickets) {
            System.out.println("  Ticket " + ticket.getTicketId() + ": checkedIn=" + ticket.isCheckedIn() + ", status=" + ticket.getStatus());
        }
    }

    public void verifyTicketCounts(int eventId) {
        System.out.println("=== VERIFY TICKET COUNTS FOR EVENT " + eventId + " ===");
        List<TicketClass> classes = getTicketClassesForEvent(eventId);
        for (TicketClass tc : classes) {
            System.out.println("  " + tc.getType() + ": Sold = " + tc.getSoldCount());
        }
        
        // Also count actual tickets
        int actualTicketCount = 0;
        for (Ticket ticket : tickets) {
            if (ticket.getEventId() == eventId && ticket.getStatus() == TicketStatus.PURCHASED) {
                actualTicketCount++;
            }
        }
        System.out.println("Actual tickets in tickets list: " + actualTicketCount);
    }
    
    public List<Attendee> getAttendeeList(int eventId) { 
        List<String[]> attendeeData = getAttendeesForEvent(eventId);
        List<Attendee> attendees = new ArrayList<>();
        
        for (String[] data : attendeeData) {
            // data[0] = userId, data[1] = attendeeId, data[2] = name, data[3] = email, data[4] = phone
            int attendeeId = Integer.parseInt(data[1]);
            Attendee attendee = userManager.findAttendeeById(attendeeId);
            if (attendee != null) {
                attendees.add(attendee);
            } else {
                System.out.println("Attendee with ID " + attendeeId + " not found in UserManager");
            }
        }
        return attendees;
    }
    
    // ----- SESSION METHODS -----
    public void addSessionToEvent(int eventId, Session session){
        Event event = getEventById(eventId);
        if(event != null && event.getEventType() == EventType.CONFERENCE){
            // Generate a proper ID for the session if it's -1
            if (session.getSessionId() <= 0) {
                // Get next available session ID
                int nextId = getNextSessionId();
                session.setSessionId(nextId);
                System.out.println("Generated new session ID: " + nextId);
            }
            session.setEventId(eventId);
            sessions.add(session);
            saveAllData();
        } else{
            throw new IllegalStateException("Only conferences can have sessions");
        }
    }
    
    private int getNextSessionId() {
        List<Session> allSessions = FileStorage.readFromFile(SESSIONS_FILE, Session::fromFileString);
        int maxId = 0;
        for (Session session : allSessions) {
            if (session.getSessionId() > maxId) {
                maxId = session.getSessionId();
            }
        }
        return maxId + 1;
    }

    public List<Session> getSessionsForEvent(int eventId){
        List<Session> allSessions = FileStorage.readFromFile(SESSIONS_FILE, Session::fromFileString);
        List<Session> eventSessions = new ArrayList<>();
        
        for (Session session : allSessions) {
            if (session.getEventId() == eventId) {
                eventSessions.add(session);
            }
        }
        
        return eventSessions;
    }
    
    public List<Session> getAllSessions() {
        return new ArrayList<>(sessions);
    }
    
    public boolean SpeakerSignIn(int sessionId, int speakerId) {
        for (Session session : sessions) {
            if (session.getSessionId() == sessionId) {
                session.addSignedInSpeaker(speakerId);
                saveAllData();
                System.out.println("Speaker " + speakerId + " signed in to session " + sessionId);
                return true;
            }
        }
        return false;
    }

    public boolean isSpeakerSignedIn(int sessionId, int speakerId) {
        for (Session session : sessions) {
            if (session.getSessionId() == sessionId) {
                return session.isSignedInSpeaker(speakerId);
            }
        }
        return false;
    }

    public boolean hasSessionConflict(int eventId, LocalDateTime startTime, LocalDateTime endTime, String room, int excludeSessionId) {
        List<Session> eventSessions = getSessionsForEvent(eventId);
        for (Session session : eventSessions) {
            if (session.getSessionId() == excludeSessionId) {
                continue;
            }
            boolean overlaps = !(endTime.isBefore(session.getStartTime()) || startTime.isAfter(session.getEndTime()));
            if (overlaps && session.getRoom().equalsIgnoreCase(room)) {
                return true;
            }
        }
        return false;
    }
}
