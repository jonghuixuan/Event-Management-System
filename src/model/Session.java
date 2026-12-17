package model;

import enums.Enums.SessionStatus;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class Session {
    private int sessionId;
    private int eventId;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String room;
    private int capacity;
    private int registeredCount;
    private List<Integer> speakerIds;
    private List<Integer> signedInSpeakerIds;
    private SessionStatus status;
    private String slidesPath;
    private String handoutsPath;
    private boolean isCompleted;
    
    // 1. Full Constructor
    public Session(int sessionId, int eventId, String title, String description, 
                   LocalDateTime startTime, LocalDateTime endTime, String room, 
                   int capacity, int registeredCount, List<Integer> speakerIds, 
                   SessionStatus status, String slidesPath, String handoutsPath) {
        this.sessionId = sessionId;
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.room = room;
        this.capacity = capacity;
        this.registeredCount = registeredCount;
        this.speakerIds = speakerIds != null ? speakerIds : new ArrayList<>();
        this.status = status;
        this.slidesPath = slidesPath;
        this.handoutsPath = handoutsPath;
        this.signedInSpeakerIds = new ArrayList<>();
        this.isCompleted = false;
    }

    // 2. Simplified Constructor
    public Session(int sessionId, int eventId, String title, LocalDateTime startTime, 
                   LocalDateTime endTime, String room, int capacity) {
        this(sessionId, eventId, title, "", startTime, endTime, room, capacity, 
             0, new ArrayList<>(), SessionStatus.SCHEDULED, null, null);
    }

    // Business Methods
    public boolean hasAvailableSpots() { return registeredCount < capacity; }
    public int getAvailableSpots() { return capacity - registeredCount; }
    public boolean isCompleted(){return isCompleted;}
    public void setCompleted(boolean completed){
        this.isCompleted = completed;
        if (completed) {
            this.status = SessionStatus.COMPLETED;
        }
    }
    
    public boolean registerAttendee() {
        if (hasAvailableSpots()) {
            registeredCount++;
            return true;
        }
        return false;
    }

    public boolean registerAttendee(int count) {
        if (registeredCount + count <= capacity) {
            registeredCount += count;
            return true;
        }
        return false;
    }

    public boolean isFull() { return registeredCount >= capacity; }

    public double getOccupancyRate() {
        if (capacity == 0) return 0.0;
        return (registeredCount * 100.0) / capacity;
    }

    public void addSpeaker(int speakerId) {
        if (!speakerIds.contains(speakerId)) speakerIds.add(speakerId);
    }

    public void removeSpeaker(int speakerId) { speakerIds.remove(Integer.valueOf(speakerId)); }
    public boolean hasSpeaker(int speakerId) { return speakerIds.contains(speakerId); }
    public boolean isSignedInSpeaker(int speakerId) {
        return signedInSpeakerIds != null && signedInSpeakerIds.contains(speakerId);
    }

    public void addSignedInSpeaker(int speakerId) {
        if (signedInSpeakerIds == null) {
            signedInSpeakerIds = new ArrayList<>();
        }
        if (!signedInSpeakerIds.contains(speakerId)) {
            signedInSpeakerIds.add(speakerId);
        }
    }

    public List<Integer> getSignedInSpeakerIds() {
        return signedInSpeakerIds;
    }

    public void setSignedInSpeakerIds(List<Integer> signedInSpeakerIds) {
        this.signedInSpeakerIds = signedInSpeakerIds;
    }

    public void complete() { this.status = SessionStatus.COMPLETED; }
    

    public boolean isHappeningNow() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    public boolean isUpcoming() { return LocalDateTime.now().isBefore(startTime); }
    
    public long getDurationMinutes() {
        return Duration.between(startTime, endTime).toMinutes();
    }

    public void uploadSlides(String path) { this.slidesPath = path; }
    public void uploadHandouts(String path) { this.handoutsPath = path; }
    

    // File Storage
    public String toFileString() {
        String speakerIdsStr = "";
        if (speakerIds != null && !speakerIds.isEmpty()) {
            speakerIdsStr = speakerIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        }
        
        // Convert signedInSpeakerIds list to comma-separated string
        String signedInSpeakerIdsStr = "";
        if (signedInSpeakerIds != null && !signedInSpeakerIds.isEmpty()) {
            signedInSpeakerIdsStr = signedInSpeakerIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        }
        
        return sessionId + "|" + 
               eventId + "|" + 
               title + "|" + 
               (description != null ? description : "") + "|" + 
               startTime + "|" + 
               endTime + "|" + 
               (room != null ? room : "") + "|" + 
               capacity + "|" + 
               registeredCount + "|" + 
               speakerIdsStr + "|" + 
               status.name() + "|" + 
               (slidesPath != null ? slidesPath : "") + "|" + 
               (handoutsPath != null ? handoutsPath : "") + "|" + 
               signedInSpeakerIdsStr + "|" +
               isCompleted;
    }
    
    public static Session fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 11) {
            System.err.println("Invalid session data: " + line);
            return null;
        }
        
        try {
            int sessionId = Integer.parseInt(parts[0]);
            int eventId = Integer.parseInt(parts[1]);
            String title = parts[2];
            String description = parts[3];
            LocalDateTime startTime = LocalDateTime.parse(parts[4]);
            LocalDateTime endTime = LocalDateTime.parse(parts[5]);
            String room = parts[6];
            int capacity = Integer.parseInt(parts[7]);
            int registeredCount = Integer.parseInt(parts[8]);
            
            // Parse speaker IDs (comma-separated)
            List<Integer> speakerIds = new ArrayList<>();
            if (parts.length > 9 && !parts[9].isEmpty()) {
                String[] speakerIdStrs = parts[9].split(",");
                for (String idStr : speakerIdStrs) {
                    speakerIds.add(Integer.parseInt(idStr));
                }
            }
            
            SessionStatus status = SessionStatus.valueOf(parts[10]);
            String slidesPath = parts.length > 11 ? parts[11] : null;
            String handoutsPath = parts.length > 12 ? parts[12] : null;
            
            // Parse signed-in speaker IDs (comma-separated)
            List<Integer> signedInSpeakerIds = new ArrayList<>();
            if (parts.length > 13 && !parts[13].isEmpty()) {
                String[] signedInStrs = parts[13].split(",");
                for (String idStr : signedInStrs) {
                    signedInSpeakerIds.add(Integer.parseInt(idStr));
                }
            }
            
            // Parse isCompleted
            boolean isCompleted = parts.length > 14 && Boolean.parseBoolean(parts[14]);
            
            Session session = new Session(sessionId, eventId, title, description, 
                            startTime, endTime, room, capacity, registeredCount, 
                            speakerIds, status, slidesPath, handoutsPath);
            session.setSignedInSpeakerIds(signedInSpeakerIds);
            session.setCompleted(isCompleted);
            
            return session;
        } catch (Exception e) {
            System.err.println("Error parsing session: " + e.getMessage());
            return null;
        }
    }

    // Display
    @Override
    public String toString() { return String.format("[%s] %s - %s", getTimeRange(), title, room); }

    public String getTimeRange() {
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        return startTime.format(timeFormatter) + " - " + endTime.format(timeFormatter);
    }

    public String getFormattedDate() {
        return startTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }

    public String getDetailedInfo() {
        return String.format("Title: %s\nDate: %s\nTime: %s (%d mins)\nRoom / Hall: %s\nStatus: %s\nCapacity: %d/%d", 
                title, getFormattedDate(), getTimeRange(), getDurationMinutes(), room, status.name(), registeredCount, capacity);
    }

    // Getters & Setters
    public int getSessionId() { return sessionId; }
    public int getEventId() { return eventId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getRoom() { return room; }
    public int getCapacity() { return capacity; }
    public int getRegisteredCount() { return registeredCount; }
    public List<Integer> getSpeakerIds() { return speakerIds; }
    public SessionStatus getStatus() { return status; }
    public String getSlidesPath() { return slidesPath; }
    public String getHandoutsPath() { return handoutsPath; }

    public void setEventId(int eventId) { this.eventId = eventId; }
    public void setSessionId(int sessionId){this.sessionId = sessionId;}
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setRoom(String room) { this.room = room; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setStatus(SessionStatus status) { this.status = status; }
}