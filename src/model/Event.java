/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package model;
import enums.Enums.TicketClassType;
import enums.Enums.EventType;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class Event{
    private int eventId;
    private String eventName;
    private String eventDescription;
    private EventType eventType;
    private String eventVenue;
    private int organizerId;
    private int eventCapacity;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String status;
    private double totalRevenue;
    private String attendanceCode;
    private boolean isCompleted;
    
    
    // ticket information
    private List<TicketClass> ticketClasses;
    private int ticketsSold;
    
    // sessions for conference
    private List<Session> sessions;
    private Object eventService;
    private boolean allSessionsCompleted;
    
    
    // Class Constructor
    public Event(int eventId, String eventName, String eventDescription, EventType eventType, LocalDateTime startDateTime, 
                LocalDateTime endDateTime, String eventVenue, int organizerId , int eventCapacity){
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDescription = eventDescription; 
        this.eventType = eventType;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.eventVenue = eventVenue;
        this.eventCapacity = eventCapacity;
        this.organizerId = organizerId;
        this.attendanceCode = "";
        this.isCompleted = false;
        this.sessions = new ArrayList<>();
        this.allSessionsCompleted = false;
        
        // Initiallize Collections
        this.ticketClasses = new ArrayList<>();
        this.sessions = new ArrayList<>();
        
        // Default values
        this.status = "PUBLISHED";
        this.ticketsSold = 0;
        this.totalRevenue = 0.0;
        
        createTicketClasses();
    }
    
    private void createTicketClasses(){
        // Create VIP ticket class
        TicketClass vip = TicketClass.createVIP(generateTicketClassId(), this.eventId);
        
        // Create Early Bird ticket class
        TicketClass earlyBird = TicketClass.createEarlyBird(generateTicketClassId(), this.eventId);
        
        // Create Standard ticket class
        TicketClass standard = TicketClass.createStandard(generateTicketClassId(), this.eventId);

        ticketClasses.add(vip);
        ticketClasses.add(earlyBird);
        ticketClasses.add(standard);
    }
    
    public TicketClass getTicketClassByType(TicketClassType type){
        for(TicketClass tc: ticketClasses){
            if(tc.getType() == type){
                return tc;
            }
        }
        return null;
    }

    // Check if a specific ticket class is available
    public boolean checkAvailability(TicketClassType type){
        TicketClass tc = getTicketClassByType(type);
        if(tc != null){
            return tc.getSoldCount() < tc.getMaxQuantity();
        }
        return false;
    }
    
    public int getAvailableTicketForClass(TicketClassType type){
        TicketClass tc = getTicketClassByType(type);
        if(tc != null){
            return tc.getMaxQuantity() - tc.getSoldCount();
        }
        return 0;
    }
    
    // TICKET SELLING METHODS
    public boolean hasAvailableTickets(){
        return ticketsSold < eventCapacity;
    }
    
    public int getTotalAvailableSeats(){
        return eventCapacity - ticketsSold;
    }
    
    public boolean sellTicket(TicketClassType type){
        TicketClass tc = getTicketClassByType(type);
        if(tc != null && tc.isAvailable()){
            tc.sellTicket();
            this.ticketsSold++ ;
            this.totalRevenue += tc.getPrice();
            return true;
        }
        return false;
    }
    
    // SESSION METHODS - FOR CONFERENCE
    public void addSession(Session session){
        if(eventType == EventType.CONFERENCE){
            this.sessions.add(session);
        }
        else{
            throw new IllegalStateException("Only conferences can have sessions");
        }
    }
    
    public void publish(){
        this.status = "PUBLISHED";
    }

    public void complete(){
        this.status = "COMPLETED";
    }
    
    // HELPER METHODS
    private int generateTicketClassId(){
        return(int)(Math.random()* 10000);
    }
    
    // DISPLAY METHODS
    public String getEventTypeDisplay(){
        return eventType.toString();
    }
    // Get summary of all ticket classes
    public String getTicketSummary(){
        StringBuilder sb = new StringBuilder();
        sb.append("Ticket Classes: \n");
        for (TicketClass tc: ticketClasses){
            sb.append(" ").append(tc.getType().getDisplayName())
                    .append(": $").append(tc.getPrice())
                    .append(" (").append(tc.getAvailableCount())
                    .append("/").append(tc.getMaxQuantity()).append(" available)\n");
            }
            return sb.toString();
    }

    // Convert to String for file storage
    public String toFileString(){
        return String.join("|", 
                String.valueOf(eventId),
                eventName, 
                eventDescription != null ? eventDescription : "",
                eventType.name(),
                startDateTime.toString(),
                endDateTime.toString(),
                eventVenue,
                String.valueOf(organizerId),
                String.valueOf(eventCapacity),
                status != null ? status : "PUBLISHED",
                String.valueOf(ticketsSold),
                String.valueOf(totalRevenue),
                attendanceCode != null ? attendanceCode : "",
                String.valueOf(isCompleted)
        );
    }
    
    // Create from file string
    public static Event fromFileString(String line){
        String[] parts = line.split("\\|", -1);
    
        // Handle both old and new format
        int eventId = Integer.parseInt(parts[0]);
        String eventName = parts[1];
        String eventDescription = parts[2];
        EventType eventType = EventType.valueOf(parts[3]);
        LocalDateTime startDateTime = LocalDateTime.parse(parts[4]);
        LocalDateTime endDateTime = LocalDateTime.parse(parts[5]);
        String eventVenue = parts[6];
        int organizerId = Integer.parseInt(parts[7]);
        int eventCapacity = Integer.parseInt(parts[8]);
        
        Event event = new Event(eventId, eventName, eventDescription, eventType, 
                                startDateTime, endDateTime, eventVenue, organizerId, eventCapacity);
        
        // Handle status (field 10)
        if (parts.length > 9) {
            event.status = parts[9];
        } else {
            event.status = "PUBLISHED";
        }
        
        // Handle ticketsSold (field 11)
        if (parts.length > 10) {
            event.ticketsSold = Integer.parseInt(parts[10]);
        }
        
        // Handle totalRevenue (field 12)
        if (parts.length > 11) {
            event.totalRevenue = Double.parseDouble(parts[11]);
        }
        
        // Handle attendanceCode (field 13)
        if (parts.length > 12 && !parts[12].isEmpty()) {
            event.attendanceCode = parts[12];
        }
        
        // Handle isCompleted (field 14)
        if (parts.length > 13 && !parts[13].isEmpty()) {
            event.isCompleted = Boolean.parseBoolean(parts[13]);
            // If isCompleted is true, ensure status is COMPLETED
            if (event.isCompleted) {
                event.status = "COMPLETED";
            }
        }
        
        return event;
    }
    
    public int getEventId(){return eventId;}
    public String getEventName(){ return eventName;}
    public String getEventDescription(){ return eventDescription;}
    public EventType getEventType(){ return eventType;}
    public String getEventTypeName(){ return eventType.getDisplayName();}
    public int getOrganizerId(){ return organizerId;}
    public LocalDateTime getStartDateTime(){ return startDateTime;}
    public LocalDateTime getEndDateTime(){ return endDateTime;}
    public String getStartDate(){
        return startDateTime.toLocalDate().toString();
    }
    public String getStartTime(){
        return startDateTime.toLocalTime().toString();
    }
    public String getEndDate(){
        return endDateTime.toLocalDate().toString();
    }
    public String getEndTime(){
        return endDateTime.toLocalTime().toString();
    }
    public String getAttendanceCode(){ return attendanceCode;}  
    public String getEventVenue(){ return eventVenue; }
    public int getEventCapacity(){ return eventCapacity; }
    public List<TicketClass> getTicketClasses(){
        if (ticketClasses == null) {
            ticketClasses = new ArrayList<>();
        }
        return ticketClasses;
    }
    public int getTicketsSold(){ return ticketsSold;}
    public int getTicketsAvailable(){ 
        // Calculate from ticket classes instead of using ticketsSold
        int totalAvailable = 0;
        if (ticketClasses != null) {
            for (TicketClass tc : ticketClasses) {
                totalAvailable += tc.getAvailableCount();
            }
        }
        return totalAvailable;
    }
    
    public String getStatus(){ 
        if (status == null) {
            return "PUBLISHED";
        }
        // If isCompleted is true but status isn't COMPLETED, fix it
        if (isCompleted && !"COMPLETED".equals(status)) {
            status = "COMPLETED";
        }
        return status;
    }

    public double getOccupancyRate(){
        if(eventCapacity == 0) return 0;
        return (ticketsSold * 100.0) / eventCapacity;
    }
    
    // Setters
    public void setEventName(String eventName){
        this.eventName = eventName;
    }
    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }
    public void setDescription(String eventDescription){
        this.eventDescription = eventDescription;
    }
    public void setEventVenue(String eventVenue){
        this.eventVenue = eventVenue;
    }
    public void setStartDateTime(LocalDateTime startDateTime){
        this.startDateTime = startDateTime;
    }
    public void setEndDateTime(LocalDateTime endDateTime){
        this.endDateTime = endDateTime;
    }
    public void setEventCapacity(int eventCapacity){
        this.eventCapacity = eventCapacity;
    }
    public void setTicketClasses(List<TicketClass> ticketClasses) {
        this.ticketClasses = ticketClasses;
    }
    public void setTicketsSold(int ticketsSold) {
        this.ticketsSold = ticketsSold;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
        if (completed) {
            this.status = "COMPLETED";
        } else {
            this.status = "PUBLISHED";
        }
    }

    public boolean isPublished(){ return "PUBLISHED".equals(status);}
    public boolean isCompleted(){ return "COMPLETED".equals(status);}

    public void setAttendanceCode(String attendanceCode) {
        this.attendanceCode = attendanceCode;
    }

    // Generate attendance code 
    public String generateAttendanceCode(){
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        this.attendanceCode = String.valueOf(code);
        return this.attendanceCode;
    }

    public boolean areAllSessionsCompleted() {
        if (eventType != EventType.CONFERENCE) {
            return true; // Non-conference events don't have sessions
        }
        if (sessions == null || sessions.isEmpty()) {
            return true; // No sessions to complete
        }
        for (Session session : sessions) {
            if (!session.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public void setSessions(List<Session> sessions) {
        this.sessions = sessions;
    }
    
    @Override
    public String toString(){
        return String.join("|", 
            String.valueOf(eventId),
            eventName, eventDescription != null ? eventDescription: "",
            eventType.name(),
            startDateTime.toString(),
            endDateTime.toString(),
            eventVenue,
            String.valueOf(organizerId),
            String.valueOf(eventCapacity),
            status,
            String.valueOf(ticketsSold),
            String.valueOf(totalRevenue),
            attendanceCode,
            String.valueOf(isCompleted)
        );
    }
}
