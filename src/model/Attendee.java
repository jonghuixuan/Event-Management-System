/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import enums.Enums.UserRole;
import java.util.List;
import java.util.ArrayList;


public class Attendee extends User{
    private int attendeeId;
    private List<Integer> ticketIds;  // IDs of tickets they bought
    
    // Constructor
    public Attendee(int userId, String username, String password, int attendeeId, String email, String phone, String gender) {
        super(userId, username, password, UserRole.ATTENDEE, email, phone, gender);
        this.attendeeId = attendeeId;
        this.ticketIds = new ArrayList<>();
    }

    public Attendee(int userId, String username, String password, int attendeeId) {
        super(userId, username, password, UserRole.ATTENDEE);
        this.attendeeId = attendeeId;
        this.ticketIds = new ArrayList<>();
    }
    
    // Ticket purchase methods
    public void purchaseTicket(int ticketId){
        ticketIds.add(ticketId);
    }
    // ==== TICKET MANAGEMENT METHODS =====
    // Add a ticket to attendee's list
    public void addTicket(int ticketId){
        if(!ticketIds.contains(ticketId)){
            ticketIds.add(ticketId);
        }
    }
    // Remove a ticket
    public void removeTicket(int ticketId) {
        if (ticketIds != null) {
            ticketIds.remove(Integer.valueOf(ticketId));
            System.out.println("Removed ticket " + ticketId + " from attendee " + attendeeId);
        }
    }
    // Check if attendee has a specific ticket
    public boolean hasTicket(int ticketId){
        return ticketIds.contains(ticketId);
    }
    // Get number of tickets
    public int getTicketCount(){
        return ticketIds.size();
    }
 
    // toFileString()
    public String toFileString(){
        StringBuilder ticketStr = new StringBuilder();
        for(int i = 0; i < ticketIds.size(); i++){
            if(i > 0) ticketStr.append(",");
            ticketStr.append(ticketIds.get(i));
        }
        
        return super.getId() + "|" + 
               super.getUsername() + "|" + 
               super.getPassword() + "|" + 
               super.getRole() + "|" + 
               (super.getEmail() != null ? super.getEmail() : "") + "|" + 
               (super.getPhone() != null ? super.getPhone() : "") + "|" + 
               attendeeId + "|" + 
               ticketStr.toString();
    }
    // fromFileString()
    public static Attendee fromFileString(String line, User baseUser){
        String[] parts = line.split("\\|", -1);
        if (parts.length < 7) {
            return null;
        }
        
        int userId = Integer.parseInt(parts[0]);
        String username = parts[1];
        String password = parts[2];
        UserRole role = UserRole.valueOf(parts[3]);
        String email = parts[4];
        String phone = parts[5];
        int attendeeId = Integer.parseInt(parts[6]);
        String gender = parts[7];
        
        Attendee attendee = new Attendee(userId, username, password, attendeeId, email, phone, gender);
        
        // Load ticket IDs if present
        if(parts.length > 7 && !parts[7].isEmpty()){
            String[] ticketIds = parts[7].split(",");
            for(String tid: ticketIds){
                attendee.addTicket(Integer.parseInt(tid));
            }
        }
        return attendee;
        
    }
    // Getters & Setters
    public int getAttendeeId(){
        return attendeeId;
    }
    public List<Integer> getTicketIds(){
        return ticketIds;
    }
    
    public void setAttendeeId(int attendeeId){
        this.attendeeId = attendeeId;
    }
    public void setTicketIds(List<Integer> ticketIds){
        this.ticketIds = ticketIds;
    }
    
    // Display 
    @Override
    public String toString(){
        return "Attendee{userId=" + super.getId() + 
                ", attendeeId=" + attendeeId +
                ", username=" + getUsername() +
                ", tickets=" + ticketIds.size() + "}";
    }
}
