package model;
import enums.Enums.UserRole;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Speaker extends User {
    private int speakerId;
    private String bio;
    private String expertise;
    private List<Integer> sessionIds; 
    
    public Speaker(int id, String username, String password, int speakerId, String email, String phone, String gender,
            String bio, String expertise, List<Integer> sessionIds){
        super(id, username, password, UserRole.SPEAKER, email, phone, gender);
        this.speakerId = speakerId;
        this.bio = (bio == null) ? "" : bio;
        this.expertise = (expertise == null) ? "" : expertise;
        this.sessionIds = (sessionIds == null) ? new ArrayList<>() : sessionIds;
    }

    // Constructor without email/phone/name (for backward compatibility)
    public Speaker(int id, String username, String password, int speakerId) {
        super(id, username, password, UserRole.SPEAKER);
        this.speakerId = speakerId;
        this.bio = "";
        this.expertise = "";
        this.sessionIds = new ArrayList<>();
    }
    
    // Constructor with email, phone, and name
    public Speaker(int id, String username, String password, int speakerId, String email, String phone, String gender) {
        super(id, username, password, UserRole.SPEAKER, email, phone, gender);
        this.speakerId = speakerId;
        this.bio = "";
        this.expertise = "";
        this.sessionIds = new ArrayList<>();
    }
    
    // Constructor with bio and expertise
    public Speaker(int id, String username, String password, int speakerId, String email, String phone, String gender,
                   String bio, String expertise) {
        super(id, username, password, UserRole.SPEAKER, email, phone, gender);
        this.speakerId = speakerId;
        this.bio = (bio == null) ? "" : bio;
        this.expertise = (expertise == null) ? "" : expertise;
        this.sessionIds = new ArrayList<>();
    }

    public String toFileString() {
        // Format: userId|username|password|role|email|phone|name|speakerId|bio|expertise|sessionIds
        String sessions = sessionIds.stream()
                                    .map(String::valueOf)
                                    .collect(Collectors.joining(","));
        return getId() + "|" + 
               getUsername() + "|" + 
               getPassword() + "|" + 
               getRole().name() + "|" + 
               (getEmail() != null ? getEmail() : "") + "|" + 
               (getPhone() != null ? getPhone() : "") + "|" +  
               speakerId + "|" + 
               bio + "|" + 
               expertise + "|" + 
               sessions;
    }

    public static Speaker fromFileString(String line, User baseUser) {
        String[] parts = line.split("\\|", -1);
        int sId = Integer.parseInt(parts[0]);
        String bio = parts[1];
        String exp = parts[2];
        
        List<Integer> sIds = new ArrayList<>();
        if (parts.length > 3 && !parts[3].isEmpty()) {
            for (String sid : parts[3].split(",")) {
                sIds.add(Integer.parseInt(sid));
            }
        }
        
        return new Speaker(baseUser.getId(), baseUser.getUsername(), baseUser.getPassword(), sId, baseUser.getEmail(), baseUser.getPhone(), baseUser.getGender());
    }

    // Getters & Setters
    public int getSpeakerId() {return speakerId; }
    public String getBio() {return bio; }
    public void setBio(String bio) {this.bio = bio; }
    public String getExpertise() {return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }
    public List<Integer> getSessionIds() { return sessionIds; }

    @Override
    public String toString(){
        return "Speaker{userId=" + getId() + 
               ", speakerId=" + speakerId + 
               ", username=" + getUsername() + 
               ", expertise=" + expertise + "}";
    }
}