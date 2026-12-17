package model;
import enums.Enums.UserRole;

public class Organizer extends User {
    private int organizerId;
    private String company;
    
    // Full constructor with all fields
    public Organizer(int id, String username, String password, int organizerId, String email, String phone, String gender, String company) {
        super(id, username, password, UserRole.ORGANIZER, email, phone, gender);
        this.organizerId = organizerId;
        this.company = (company == null) ? "" : company;
    }
    
    // Constructor without email/phone/name (for backward compatibility)
    public Organizer(int id, String username, String password, int organizerId, String company) {
        super(id, username, password, UserRole.ORGANIZER);
        this.organizerId = organizerId;
        this.company = (company == null) ? "" : company;
    }
    
    // Simple constructor (for registration)
    public Organizer(int id, String username, String password, int organizerId) {
        super(id, username, password, UserRole.ORGANIZER);
        this.organizerId = organizerId;
        this.company = "";
    }

    @Override
    public String toFileString() {
        // Format: userId|username|password|role|email|phone|name|organizerId|company
        return getId() + "|" + 
               getUsername() + "|" + 
               getPassword() + "|" + 
               getRole().name() + "|" + 
               (getEmail() != null ? getEmail() : "") + "|" + 
               (getPhone() != null ? getPhone() : "") + "|" + 
               organizerId + "|" + 
               (company != null ? company : "");
    }

    public static Organizer fromFileString(String line, User baseUser) {
        String[] parts = line.split("\\|", -1);
        int orgId = Integer.parseInt(parts[0]);
        String company = parts.length > 1 ? parts[1] : "";
        
        return new Organizer(
            baseUser.getId(), 
            baseUser.getUsername(), 
            baseUser.getPassword(), 
            orgId, 
            baseUser.getEmail(), 
            baseUser.getPhone(), 
            baseUser.getGender(), 
            company
        );
    }

    // Getters & Setters
    public int getOrganizerId(){ return organizerId; }
    public String getCompany(){ return company; }
    public void setOrganizerId(int organizerId){ this.organizerId = organizerId;}
    public void setCompany(String company){ this.company = company; }

    @Override
    public String toString() {
        return "Organizer{userId=" + getId() + 
               ", organizerId=" + organizerId + 
               ", username=" + getUsername() + 
               ", company=" + company + "}";
    }
}